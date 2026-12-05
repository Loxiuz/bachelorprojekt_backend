package com.bachelorprojekt_backend.service;

import com.bachelorprojekt_backend.dto.DeviceEventListItemResponse;
import com.bachelorprojekt_backend.model.Device;
import com.bachelorprojekt_backend.model.DeviceEvent;
import com.bachelorprojekt_backend.model.Door;
import com.bachelorprojekt_backend.repository.DeviceEventRepository;
import com.bachelorprojekt_backend.types.DeviceEventType;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class DeviceEventServiceTest {
    private final DeviceEventRepository repository = mock(DeviceEventRepository.class);
    private final DeviceEventService service = new DeviceEventService(repository, new DoorAddressFormatter());

    @Test
    void mapsWhereWhenAndScenarioFromDeviceEvent() {
        DeviceEvent event = event("Main entrance", "Ground floor", Instant.parse("2026-01-01T10:00:00Z"),
                DeviceEventType.DOOR_OPENED);
        when(repository.findAllByOrderByOccurredAtDesc()).thenReturn(List.of(event));

        List<DeviceEventListItemResponse> response = service.getEvents();

        assertEquals(1, response.size());
        assertEquals(event.getId(), response.getFirst().id());
        assertEquals("Main entrance (Ground floor)", response.getFirst().where());
        assertEquals(Instant.parse("2026-01-01T10:00:00Z"), response.getFirst().when());
        assertEquals("DOOR_OPENED", response.getFirst().scenario());
        verify(repository).findAllByOrderByOccurredAtDesc();
    }

    @Test
    void failsIfDoorHasNoNameOrLocation() {
        DeviceEvent event = event("  ", null, Instant.parse("2026-01-01T10:00:00Z"), DeviceEventType.DOOR_OPENED);

        IllegalStateException error = assertThrows(IllegalStateException.class, () -> service.toResponse(event));

        assertEquals("Door " + event.getDevice().getDoor().getId() + " has neither name nor location", error.getMessage());
    }

    private DeviceEvent event(String doorName, String location, Instant occurredAt, DeviceEventType eventType) {
        Door door = new Door();
        door.setId(UUID.randomUUID());
        door.setName(doorName);
        door.setLocation(location);

        Device device = new Device();
        device.setDoor(door);

        DeviceEvent event = new DeviceEvent();
        event.setId(UUID.randomUUID());
        event.setDevice(device);
        event.setOccurredAt(occurredAt);
        event.setEventType(eventType);
        return event;
    }
}
