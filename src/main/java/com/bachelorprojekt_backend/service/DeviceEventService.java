package com.bachelorprojekt_backend.service;

import com.bachelorprojekt_backend.dto.DeviceEventListItemResponse;
import com.bachelorprojekt_backend.model.Device;
import com.bachelorprojekt_backend.model.DeviceEvent;
import com.bachelorprojekt_backend.model.Door;
import com.bachelorprojekt_backend.repository.DeviceEventRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class DeviceEventService {
    private final DeviceEventRepository deviceEventRepository;

    public DeviceEventService(DeviceEventRepository deviceEventRepository) {
        this.deviceEventRepository = deviceEventRepository;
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
                formatWhere(device.getDoor()),
                event.getOccurredAt(),
                event.getEventType().name()
        );
    }

    private String formatWhere(Door door) {
        String name = trimToNull(door.getName());
        String location = trimToNull(door.getLocation());

        if (name != null && location != null) {
            return name + " (" + location + ")";
        }
        if (name != null) {
            return name;
        }
        if (location != null) {
            return location;
        }

        log.warn("Door {} has neither name nor location", door.getId());
        throw new IllegalStateException("Door " + door.getId() + " has neither name nor location");
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
