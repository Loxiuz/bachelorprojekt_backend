package com.bachelorprojekt_backend.service;

import com.bachelorprojekt_backend.dto.ActivityListItemResponse;
import com.bachelorprojekt_backend.model.Alarm;
import com.bachelorprojekt_backend.model.Device;
import com.bachelorprojekt_backend.model.DeviceEvent;
import com.bachelorprojekt_backend.repository.AlarmRepository;
import com.bachelorprojekt_backend.repository.DeviceEventRepository;
import com.bachelorprojekt_backend.types.ActivityTab;
import com.bachelorprojekt_backend.types.DeviceEventType;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

@Service
public class ActivityFeedService {
    private final AlarmRepository alarmRepository;
    private final DeviceEventRepository deviceEventRepository;
    private final DoorAddressFormatter doorAddressFormatter;

    public ActivityFeedService(AlarmRepository alarmRepository,
                               DeviceEventRepository deviceEventRepository,
                               DoorAddressFormatter doorAddressFormatter) {
        this.alarmRepository = alarmRepository;
        this.deviceEventRepository = deviceEventRepository;
        this.doorAddressFormatter = doorAddressFormatter;
    }

    public List<ActivityListItemResponse> getActivities(String tab, String query) {
        ActivityTab activityTab = ActivityTab.from(tab);
        String normalizedQuery = normalize(query);

        List<ActivityListItemResponse> items = switch (activityTab) {
            case ALL -> allItems();
            case EVENTS -> eventItems();
            case MONITORING -> alarmItems();
            case OPENINGS -> openingItems();
        };

        return items.stream()
                .filter(item -> matches(item, normalizedQuery))
                .sorted(Comparator.comparing(ActivityListItemResponse::when).reversed())
                .toList();
    }

    private List<ActivityListItemResponse> allItems() {
        List<ActivityListItemResponse> items = new ArrayList<>();
        items.addAll(alarmItems());
        items.addAll(eventItems());
        return items;
    }

    private List<ActivityListItemResponse> alarmItems() {
        return alarmRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(this::toAlarmResponse)
                .toList();
    }

    private List<ActivityListItemResponse> eventItems() {
        return deviceEventRepository.findAllByOrderByOccurredAtDesc().stream()
                .map(this::toEventResponse)
                .toList();
    }

    private List<ActivityListItemResponse> openingItems() {
        return deviceEventRepository.findAllByEventTypeOrderByOccurredAtDesc(DeviceEventType.DOOR_OPENED).stream()
                .map(this::toEventResponse)
                .toList();
    }

    private ActivityListItemResponse toAlarmResponse(Alarm alarm) {
        Device device = requireDevice(alarm.getDevice(), "Alarm " + alarm.getId());
        return new ActivityListItemResponse(
                alarm.getId(),
                "ALARM",
                alarm.getCreatedAt(),
                device.getId(),
                device.getName(),
                resolveAddress(device, "Alarm " + alarm.getId()),
                alarm.getType().name(),
                alarm.isAcknowledged()
        );
    }

    private ActivityListItemResponse toEventResponse(DeviceEvent event) {
        Device device = requireDevice(event.getDevice(), "Device event " + event.getId());
        return new ActivityListItemResponse(
                event.getId(),
                "EVENT",
                event.getOccurredAt(),
                device.getId(),
                device.getName(),
                resolveAddress(device, "Device event " + event.getId()),
                event.getEventType().name(),
                null
        );
    }

    private Device requireDevice(Device device, String owner) {
        if (device == null) {
            throw new IllegalStateException(owner + " is missing device relation");
        }
        return device;
    }

    private String resolveAddress(Device device, String owner) {
        if (device.getDoor() == null) {
            throw new IllegalStateException(owner + " is missing door relation");
        }
        return doorAddressFormatter.format(device.getDoor());
    }

    private boolean matches(ActivityListItemResponse item, String query) {
        if (query == null) {
            return true;
        }
        return contains(item.deviceName(), query)
                || contains(item.deviceId() == null ? null : item.deviceId().toString(), query)
                || contains(item.address(), query)
                || contains(item.event(), query);
    }

    private boolean contains(String value, String query) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(query);
    }

    private String normalize(String query) {
        if (query == null) {
            return null;
        }
        String trimmed = query.trim().toLowerCase(Locale.ROOT);
        return trimmed.isEmpty() ? null : trimmed;
    }
}
