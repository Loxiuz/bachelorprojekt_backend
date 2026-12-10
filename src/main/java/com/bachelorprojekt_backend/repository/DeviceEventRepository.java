package com.bachelorprojekt_backend.repository;

import com.bachelorprojekt_backend.model.DeviceEvent;
import com.bachelorprojekt_backend.types.DeviceEventType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface DeviceEventRepository extends JpaRepository<DeviceEvent, UUID> {
    long countByDeviceIdAndEventTypeAndOccurredAtAfterAndOccurredAtLessThanEqual(
            UUID deviceId, DeviceEventType eventType, Instant startExclusive, Instant endInclusive);

    List<DeviceEvent> findAllByOrderByOccurredAtDesc();
    List<DeviceEvent> findAllByEventTypeOrderByOccurredAtDesc(DeviceEventType eventType);
    List<DeviceEvent> findAllByDevice_Door_Tenant_IdOrderByOccurredAtDesc(UUID tenantId);
    List<DeviceEvent> findAllByEventTypeAndDevice_Door_Tenant_IdOrderByOccurredAtDesc(DeviceEventType eventType, UUID tenantId);
}
