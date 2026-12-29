package com.bachelorprojekt_backend.service;

import com.bachelorprojekt_backend.dto.ActivityListItemResponse;
import com.bachelorprojekt_backend.model.Alarm;
import com.bachelorprojekt_backend.model.Device;
import com.bachelorprojekt_backend.model.DeviceEvent;
import com.bachelorprojekt_backend.model.Door;
import com.bachelorprojekt_backend.repository.AlarmRepository;
import com.bachelorprojekt_backend.repository.DeviceEventRepository;
import com.bachelorprojekt_backend.types.DeviceEventType;
import com.bachelorprojekt_backend.types.RuleType;
import com.bachelorprojekt_backend.types.Severity;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Pageable;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ActivityServiceTest {
    private final AlarmRepository alarmRepository = mock(AlarmRepository.class);
    private final DeviceEventRepository eventRepository = mock(DeviceEventRepository.class);
    private final TenantAccessService tenantAccessService = mock(TenantAccessService.class);
    private final UUID tenantId = UUID.randomUUID();
    private final ActivityService service =
            new ActivityService(alarmRepository, eventRepository, new DoorAddressFormatter(), tenantAccessService);

    @Test
    void allTabReturnsMergedActivitiesSortedByTime() {
        Alarm alarm = alarm("Alarm device", "Main entrance", "Ground floor",
                Instant.parse("2026-01-01T10:00:00Z"), RuleType.HIGH_ACTIVITY, false);
        DeviceEvent event = event("Event device", "Back door", "Floor 1",
                Instant.parse("2026-01-01T11:00:00Z"), DeviceEventType.DOOR_OPENED);

        when(tenantAccessService.getCurrentTenantId()).thenReturn(tenantId);
        when(alarmRepository.findAllByDevice_Door_Tenant_IdOrderByCreatedAtDesc(eq(tenantId), any(Pageable.class)))
                .thenReturn(List.of(alarm));
        when(eventRepository.findAllByDevice_Door_Tenant_IdOrderByOccurredAtDesc(eq(tenantId), any(Pageable.class)))
                .thenReturn(List.of(event));

        List<ActivityListItemResponse> response = service.getActivities("all", null, 0, 50);

        assertEquals(2, response.size());
        assertEquals("EVENT", response.get(0).category());
        assertEquals("ALARM", response.get(1).category());
        verify(alarmRepository).findAllByDevice_Door_Tenant_IdOrderByCreatedAtDesc(eq(tenantId), any(Pageable.class));
        verify(eventRepository).findAllByDevice_Door_Tenant_IdOrderByOccurredAtDesc(eq(tenantId), any(Pageable.class));
    }

    @Test
    void openingsTabReturnsDoorOpenedEventsOnly() {
        DeviceEvent opened = event("Event device", "Back door", "Floor 1",
                Instant.parse("2026-01-01T11:00:00Z"), DeviceEventType.DOOR_OPENED);
        when(tenantAccessService.getCurrentTenantId()).thenReturn(tenantId);
        when(eventRepository.findAllByEventTypeAndDevice_Door_Tenant_IdOrderByOccurredAtDesc(
                eq(DeviceEventType.DOOR_OPENED), eq(tenantId), any(Pageable.class)))
                .thenReturn(List.of(opened));

        List<ActivityListItemResponse> response = service.getActivities("openings", null, 0, 50);

        assertEquals(1, response.size());
        assertEquals("EVENT", response.getFirst().category());
        assertEquals("DOOR_OPENED", response.getFirst().event());
    }

    @Test
    void monitoringTabReturnsAlarmsOnly() {
        Alarm alarm = alarm("Alarm device", "Main entrance", "Ground floor",
                Instant.parse("2026-01-01T10:00:00Z"), RuleType.LOW_BATTERY, true);
        when(tenantAccessService.getCurrentTenantId()).thenReturn(tenantId);
        when(alarmRepository.findAllByDevice_Door_Tenant_IdOrderByCreatedAtDesc(eq(tenantId), any(Pageable.class)))
                .thenReturn(List.of(alarm));

        List<ActivityListItemResponse> response = service.getActivities("overvågning", null, 0, 50);

        assertEquals(1, response.size());
        assertEquals("ALARM", response.getFirst().category());
        assertEquals("LOW_BATTERY", response.getFirst().event());
        assertEquals(true, response.getFirst().acknowledged());
    }

    @Test
    void queryFiltersOnDeviceAddressAndEventFields() {
        Alarm alarm = alarm("Alpha Unit", "Main entrance", "Ground floor",
                Instant.parse("2026-01-01T10:00:00Z"), RuleType.HIGH_ACTIVITY, false);
        DeviceEvent event = event("Beta Unit", "Back door", "Floor 1",
                Instant.parse("2026-01-01T11:00:00Z"), DeviceEventType.DOOR_OPENED);

        when(tenantAccessService.getCurrentTenantId()).thenReturn(tenantId);
        when(alarmRepository.findAllByDevice_Door_Tenant_IdOrderByCreatedAtDesc(eq(tenantId), any(Pageable.class)))
                .thenReturn(List.of(alarm));
        when(eventRepository.findAllByDevice_Door_Tenant_IdOrderByOccurredAtDesc(eq(tenantId), any(Pageable.class)))
                .thenReturn(List.of(event));

        List<ActivityListItemResponse> byDevice = service.getActivities("all", "beta", 0, 50);
        List<ActivityListItemResponse> byAddress = service.getActivities("all", "ground", 0, 50);
        List<ActivityListItemResponse> byEvent = service.getActivities("all", "door_opened", 0, 50);

        assertEquals(1, byDevice.size());
        assertEquals("Beta Unit", byDevice.getFirst().deviceName());
        assertEquals(1, byAddress.size());
        assertEquals("Alpha Unit", byAddress.getFirst().deviceName());
        assertEquals(1, byEvent.size());
        assertEquals("DOOR_OPENED", byEvent.getFirst().event());
    }

    @Test
    void invalidTabReturnsBadRequest() {
        when(tenantAccessService.getCurrentTenantId()).thenReturn(tenantId);
        ResponseStatusException error =
                assertThrows(ResponseStatusException.class, () -> service.getActivities("unknown", null, 0, 50));
        assertEquals(400, error.getStatusCode().value());
    }

    @Test
    void paginationReturnsOnlyRequestedPage() {
        Alarm first = alarm("Alpha Unit", "Main entrance", "Ground floor",
                Instant.parse("2026-01-01T10:00:00Z"), RuleType.HIGH_ACTIVITY, false);
        Alarm second = alarm("Beta Unit", "Back door", "Floor 1",
                Instant.parse("2026-01-01T09:00:00Z"), RuleType.HIGH_ACTIVITY, false);
        Alarm third = alarm("Gamma Unit", "Side door", "Floor 2",
                Instant.parse("2026-01-01T08:00:00Z"), RuleType.HIGH_ACTIVITY, false);
        List<Alarm> alarms = List.of(first, second, third);
        when(tenantAccessService.getCurrentTenantId()).thenReturn(tenantId);
        when(alarmRepository.findAllByDevice_Door_Tenant_IdOrderByCreatedAtDesc(eq(tenantId), any(Pageable.class)))
                .thenAnswer(invocation -> {
                    Pageable pageable = invocation.getArgument(1);
                    int fromIndex = (int) pageable.getOffset();
                    int toIndex = Math.min(fromIndex + pageable.getPageSize(), alarms.size());
                    if (fromIndex >= alarms.size()) {
                        return List.of();
                    }
                    return alarms.subList(fromIndex, toIndex);
                });

        List<ActivityListItemResponse> response = service.getActivities("alarms", null, 1, 2);

        assertEquals(1, response.size());
        assertEquals("Gamma Unit", response.getFirst().deviceName());
    }

    @Test
    void invalidPaginationReturnsBadRequest() {
        when(tenantAccessService.getCurrentTenantId()).thenReturn(tenantId);

        ResponseStatusException invalidPage =
                assertThrows(ResponseStatusException.class, () -> service.getActivities("all", null, -1, 10));
        ResponseStatusException invalidSize =
                assertThrows(ResponseStatusException.class, () -> service.getActivities("all", null, 0, 0));
        ResponseStatusException tooLargeSize =
                assertThrows(ResponseStatusException.class, () -> service.getActivities("all", null, 0, 201));

        assertEquals(400, invalidPage.getStatusCode().value());
        assertEquals(400, invalidSize.getStatusCode().value());
        assertEquals(400, tooLargeSize.getStatusCode().value());
    }

    private Alarm alarm(String deviceName, String doorName, String doorLocation, Instant createdAt,
                        RuleType ruleType, boolean acknowledged) {
        Device device = device(deviceName, doorName, doorLocation);
        Alarm alarm = new Alarm();
        alarm.setId(UUID.randomUUID());
        alarm.setDevice(device);
        alarm.setCreatedAt(createdAt);
        alarm.setType(ruleType);
        alarm.setSeverity(Severity.HIGH);
        alarm.setAcknowledged(acknowledged);
        return alarm;
    }

    private DeviceEvent event(String deviceName, String doorName, String doorLocation, Instant occurredAt,
                              DeviceEventType eventType) {
        Device device = device(deviceName, doorName, doorLocation);
        DeviceEvent event = new DeviceEvent();
        event.setId(UUID.randomUUID());
        event.setDevice(device);
        event.setOccurredAt(occurredAt);
        event.setEventType(eventType);
        return event;
    }

    private Device device(String name, String doorName, String doorLocation) {
        Door door = new Door();
        door.setId(UUID.randomUUID());
        door.setName(doorName);
        door.setLocation(doorLocation);

        Device device = new Device();
        device.setId(UUID.randomUUID());
        device.setName(name);
        device.setDoor(door);
        return device;
    }
}
