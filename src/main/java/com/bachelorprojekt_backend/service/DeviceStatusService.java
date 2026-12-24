package com.bachelorprojekt_backend.service;

import com.bachelorprojekt_backend.dto.CurrentStatusResponse;
import com.bachelorprojekt_backend.dto.DeviceStatusDTO;
import com.bachelorprojekt_backend.dto.DigitalDoorStatusDTO;
import com.bachelorprojekt_backend.dto.EntryPhoneStatusDTO;
import com.bachelorprojekt_backend.model.CurrentStatusReading;
import com.bachelorprojekt_backend.model.Device;
import com.bachelorprojekt_backend.model.DeviceEvent;
import com.bachelorprojekt_backend.model.StatusReading;
import com.bachelorprojekt_backend.model.StatusReadingState;
import com.bachelorprojekt_backend.repository.CurrentStatusReadingRepository;
import com.bachelorprojekt_backend.repository.DeviceRepository;
import com.bachelorprojekt_backend.repository.DeviceEventRepository;
import com.bachelorprojekt_backend.repository.StatusReadingRepository;
import com.bachelorprojekt_backend.types.DeviceEventType;
import com.bachelorprojekt_backend.types.DeviceType;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

@Service
public class DeviceStatusService {

    private final DeviceRepository deviceRepository;
    private final StatusReadingRepository statusReadingRepository;
    private final CurrentStatusReadingRepository currentStatusReadingRepository;
    private final DeviceEventRepository deviceEventRepository;
    private final RuleService ruleService;
    private final TenantAccessService tenantAccessService;

    public DeviceStatusService(DeviceRepository deviceRepository, StatusReadingRepository statusReadingRepository,
                               CurrentStatusReadingRepository currentStatusReadingRepository,
                               DeviceEventRepository deviceEventRepository, RuleService ruleService, TenantAccessService tenantAccessService) {
        this.deviceRepository = deviceRepository;
        this.statusReadingRepository = statusReadingRepository;
        this.currentStatusReadingRepository = currentStatusReadingRepository;
        this.deviceEventRepository = deviceEventRepository;
        this.ruleService = ruleService;
        this.tenantAccessService = tenantAccessService;
    }

    @Transactional
    public void saveDeviceStatus(DeviceStatusDTO deviceStatusDTO, UUID deviceId) {
        Device device = deviceRepository.findByIdForStatusUpdate(deviceId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Device not found"));
        if (deviceStatusDTO.deviceType() != device.getDeviceType()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Status payload does not match device type " + device.getDeviceType());
        }
        StatusReadingState nextState = toState(device, deviceStatusDTO);

        CurrentStatusReading currentStatusReading = currentStatusReadingRepository.findByDevice(device);
        if (currentStatusReading != null) {
            if (!deviceStatusDTO.readAt().isAfter(currentStatusReading.getReadAt())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Status timestamp must be newer than the current status");
            }
            createEvents(device, deviceStatusDTO, currentStatusReading, nextState);
            statusReadingRepository.save(fromCurrentStatusReading(currentStatusReading));
        } else {
            currentStatusReading = new CurrentStatusReading();
            currentStatusReading.setId(UUID.randomUUID());
            currentStatusReading.setDevice(device);
        }

        currentStatusReading.setReadAt(deviceStatusDTO.readAt());
        currentStatusReading.setState(nextState);
        currentStatusReadingRepository.save(currentStatusReading);
    }

    private void createEvents(Device device, DeviceStatusDTO status, CurrentStatusReading currentStatusReading,
                              StatusReadingState nextState) {
      switch (device.getDeviceType()) {
          case DIGITAL_DOOR -> handleDigitalDoorEvents(requireStatusType(status, DigitalDoorStatusDTO.class, device.getDeviceType()),
                  currentStatusReading, device, nextState);
          case ENTRY_PHONE -> handleEntryPhoneEvents(requireStatusType(status, EntryPhoneStatusDTO.class, device.getDeviceType()),
                  currentStatusReading, device, nextState);
          default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                  "Unsupported status payload for device type " + device.getDeviceType());
      }
    }

    private StatusReadingState toState(Device device, DeviceStatusDTO status) {
        switch (device.getDeviceType()) {
            case DIGITAL_DOOR -> {
                DigitalDoorStatusDTO digitalDoorStatus = requireStatusType(status, DigitalDoorStatusDTO.class, device.getDeviceType());
                return StatusReadingState.fromDigitalDoor(status.batteryLevel(), digitalDoorStatus.locked(),
                        digitalDoorStatus.doorOpen(), status.isOnline());
            }
            case ENTRY_PHONE -> {
                EntryPhoneStatusDTO entryPhoneStatus = requireStatusType(status, EntryPhoneStatusDTO.class, device.getDeviceType());
                return StatusReadingState.fromEntryPhone(status.batteryLevel(), status.isOnline(),
                        entryPhoneStatus.signalStrength(), entryPhoneStatus.status());
            }
            default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Unsupported status payload for device type " + device.getDeviceType());
        }
    }

    private <T extends DeviceStatusDTO> T requireStatusType(DeviceStatusDTO status, Class<T> expectedType, DeviceType deviceType) {
        if (expectedType.isInstance(status)) {
            return expectedType.cast(status);
        }
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                "Status payload does not match device type " + deviceType);
    }

    private void handleDigitalDoorEvents(DigitalDoorStatusDTO status, CurrentStatusReading currentStatusReading,
                                         Device device, StatusReadingState nextState) {
        if (Boolean.FALSE.equals(currentStatusReading.getState().getDoorOpen())
                && Boolean.TRUE.equals(status.doorOpen())) {
            DeviceEvent event = new DeviceEvent();
            event.setId(UUID.randomUUID());
            event.setDevice(device);
            event.setEventType(DeviceEventType.DOOR_OPENED);
            event.setOccurredAt(status.readAt());
            deviceEventRepository.save(event);
            ruleService.evaluateEventAndState(event, nextState);
        }
    }

    private void handleEntryPhoneEvents(EntryPhoneStatusDTO status, CurrentStatusReading currentStatusReading,
                                        Device device, StatusReadingState nextState) {
        if (currentStatusReading.getState().getEntryPhoneStatus() != status.status()) {
            DeviceEvent event = new DeviceEvent();
            event.setId(UUID.randomUUID());
            event.setDevice(device);
            event.setEventType(DeviceEventType.STATUS_CHANGED);
            event.setOccurredAt(status.readAt());
            deviceEventRepository.save(event);
            ruleService.evaluateEventAndState(event, nextState);
        }
    }

    public StatusReading fromCurrentStatusReading(CurrentStatusReading currentStatusReading) {
        StatusReading statusReading = new StatusReading();
        statusReading.setId(UUID.randomUUID());
        statusReading.setDevice(currentStatusReading.getDevice());
        statusReading.setReadAt(currentStatusReading.getReadAt());
        statusReading.setState(currentStatusReading.getState());
        return statusReading;
    }

    public List<CurrentStatusResponse> getAllCurrentStatusesByDoor() {
        UUID tenantId = tenantAccessService.getCurrentTenantId();
        List<CurrentStatusReading> currentStatusReadings = currentStatusReadingRepository.findAllByDeviceDoorTenantId(tenantId);
        Map<UUID, CurrentStatusResponse> responsesByDoor = new LinkedHashMap<>();

        for (CurrentStatusReading reading : currentStatusReadings) {
            UUID doorId = reading.getDevice().getDoor().getId();
            UUID deviceId = reading.getDevice().getId();
            CurrentStatusResponse response = responsesByDoor.computeIfAbsent(doorId, ignored -> new CurrentStatusResponse());
            response.setDoorId(doorId);
            switch (reading.getDevice().getDeviceType()) {
                case DIGITAL_DOOR -> response.setDigitalDoorStatus(deviceId, new DigitalDoorStatusDTO(
                            reading.getReadAt(),
                            reading.getState().getBatteryLevel(),
                            reading.getState().getIsOnline(),
                            reading.getState().getLocked(),
                            reading.getState().getDoorOpen()
                    ));
                case ENTRY_PHONE -> response.setEntryPhoneStatus(deviceId, new EntryPhoneStatusDTO(
                            reading.getReadAt(),
                            reading.getState().getBatteryLevel(),
                            reading.getState().getIsOnline(),
                            reading.getState().getSignalStrength(),
                            reading.getState().getEntryPhoneStatus())
                    );
                default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Unsupported device type " + reading.getDevice().getDeviceType());
            }
        }

        return new ArrayList<>(responsesByDoor.values());
    }
}

