package com.bachelorprojekt_backend.repository;

import com.bachelorprojekt_backend.model.Alarm;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AlarmRepository extends JpaRepository<Alarm, UUID> {
    @EntityGraph(attributePaths = {"device", "device.door"})
    List<Alarm> findAllByDevice_Door_Tenant_IdOrderByCreatedAtDesc(UUID tenantId, Pageable pageable);

    Optional<Alarm> findByIdAndDevice_Door_Tenant_Id(UUID alarmId, UUID tenantId);
}
