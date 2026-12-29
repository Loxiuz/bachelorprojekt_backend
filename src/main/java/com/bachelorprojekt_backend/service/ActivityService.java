package com.bachelorprojekt_backend.service;

import com.bachelorprojekt_backend.dto.ActivityListItemResponse;
import com.bachelorprojekt_backend.model.Alarm;
import com.bachelorprojekt_backend.model.Device;
import com.bachelorprojekt_backend.model.DeviceEvent;
import com.bachelorprojekt_backend.repository.AlarmRepository;
import com.bachelorprojekt_backend.repository.DeviceEventRepository;
import com.bachelorprojekt_backend.types.ActivityTab;
import com.bachelorprojekt_backend.types.DeviceEventType;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import static org.springframework.http.HttpStatus.BAD_REQUEST;

@Service
public class ActivityService {
    private static final int MAX_PAGE_SIZE = 200;
    private final AlarmRepository alarmRepository;
    private final DeviceEventRepository deviceEventRepository;
    private final DoorAddressFormatter doorAddressFormatter;
    private final TenantAccessService tenantAccessService;

    public ActivityService(AlarmRepository alarmRepository,
                           DeviceEventRepository deviceEventRepository,
                           DoorAddressFormatter doorAddressFormatter,
                           TenantAccessService tenantAccessService) {
        this.alarmRepository = alarmRepository;
        this.deviceEventRepository = deviceEventRepository;
        this.doorAddressFormatter = doorAddressFormatter;
        this.tenantAccessService = tenantAccessService;
    }

    public List<ActivityListItemResponse> getActivities(String tab, String query, int page, int size) {
        ActivityTab activityTab = ActivityTab.from(tab);
        String normalizedQuery = normalize(query);
        validatePagination(page, size);
        UUID tenantId = tenantAccessService.getCurrentTenantId();

        if (normalizedQuery == null) {
            return switch (activityTab) {
                case ALL -> allItems(tenantId, page, size);
                case EVENTS -> eventItems(tenantId, PageRequest.of(page, size));
                case ALARMS -> alarmItems(tenantId, PageRequest.of(page, size));
                case OPENINGS -> openingItems(tenantId, PageRequest.of(page, size));
            };
        }

        List<ActivityListItemResponse> items = switch (activityTab) {
            case ALL -> allItems(tenantId, Pageable.unpaged());
            case EVENTS -> eventItems(tenantId, Pageable.unpaged());
            case ALARMS -> alarmItems(tenantId, Pageable.unpaged());
            case OPENINGS -> openingItems(tenantId, Pageable.unpaged());
        };

        List<ActivityListItemResponse> filteredItems = items.stream()
                .filter(item -> matches(item, normalizedQuery))
                .sorted(Comparator.comparing(ActivityListItemResponse::when).reversed())
                .toList();

        return paginate(filteredItems, page, size);
    }

    private List<ActivityListItemResponse> allItems(UUID tenantId, Pageable pageable) {
        List<ActivityListItemResponse> items = new ArrayList<>();
        items.addAll(alarmItems(tenantId, pageable));
        items.addAll(eventItems(tenantId, pageable));
        return items;
    }

    private List<ActivityListItemResponse> allItems(UUID tenantId, int page, int size) {
        int fetchSize = (int) Math.min((long) (page + 1) * size, Integer.MAX_VALUE);
        Pageable fetchPage = PageRequest.of(0, fetchSize);

        List<ActivityListItemResponse> items = new ArrayList<>();
        items.addAll(alarmItems(tenantId, fetchPage));
        items.addAll(eventItems(tenantId, fetchPage));

        List<ActivityListItemResponse> sortedItems = items.stream()
                .sorted(Comparator.comparing(ActivityListItemResponse::when).reversed())
                .toList();
        return paginate(sortedItems, page, size);
    }

    private List<ActivityListItemResponse> alarmItems(UUID tenantId, Pageable pageable) {
        return alarmRepository.findAllByDevice_Door_Tenant_IdOrderByCreatedAtDesc(tenantId, pageable).stream()
                .map(this::toAlarmResponse)
                .toList();
    }

    private List<ActivityListItemResponse> eventItems(UUID tenantId, Pageable pageable) {
        return deviceEventRepository.findAllByDevice_Door_Tenant_IdOrderByOccurredAtDesc(tenantId, pageable).stream()
                .map(this::toEventResponse)
                .toList();
    }

    private List<ActivityListItemResponse> openingItems(UUID tenantId, Pageable pageable) {
        return deviceEventRepository.findAllByEventTypeAndDevice_Door_Tenant_IdOrderByOccurredAtDesc(
                        DeviceEventType.DOOR_OPENED, tenantId, pageable).stream()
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

    private List<ActivityListItemResponse> paginate(List<ActivityListItemResponse> items, int page, int size) {
        int fromIndex = page * size;
        if (fromIndex >= items.size()) {
            return List.of();
        }
        int toIndex = Math.min(fromIndex + size, items.size());
        return items.subList(fromIndex, toIndex);
    }

    private void validatePagination(int page, int size) {
        if (page < 0) {
            throw new ResponseStatusException(BAD_REQUEST, "Page must be greater than or equal to 0");
        }
        if (size <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "Size must be greater than 0");
        }
        if (size > MAX_PAGE_SIZE) {
            throw new ResponseStatusException(BAD_REQUEST, "Size must be less than or equal to " + MAX_PAGE_SIZE);
        }
    }
}
