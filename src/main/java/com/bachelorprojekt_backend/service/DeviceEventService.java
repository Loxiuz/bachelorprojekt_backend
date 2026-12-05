package com.bachelorprojekt_backend.service;

import com.bachelorprojekt_backend.dto.DeviceEventListItemResponse;
import com.bachelorprojekt_backend.model.Device;
import com.bachelorprojekt_backend.model.DeviceEvent;
import com.bachelorprojekt_backend.repository.DeviceEventRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class DeviceEventService {
    private final DeviceEventRepository deviceEventRepository;
    private final DoorAddressFormatter doorAddressFormatter;

    public DeviceEventService(DeviceEventRepository deviceEventRepository,
                              DoorAddressFormatter doorAddressFormatter) {
        this.deviceEventRepository = deviceEventRepository;
        this.doorAddressFormatter = doorAddressFormatter;
    }

    public List<DeviceEventListItemResponse> getEvents() {
        return deviceEventRepository.findAllByOrderByOccurredAtDesc().stream().map(this::toResponse).toList();
    }

    DeviceEventListItemResponse toResponse(DeviceEvent event) {
        Device device = event.getDevice();
        if (device == null || device.getDoor() == null) {
            log.warn("Device event {} is missing device or door relation", event.getId());
            throw new IllegalStateException("Device event " + event.getId() + " is missing device or door relation");
        }

        return new DeviceEventListItemResponse(
                event.getId(),
                doorAddressFormatter.format(device.getDoor()),
                event.getOccurredAt(),
                event.getEventType().name()
        );
    }
}
