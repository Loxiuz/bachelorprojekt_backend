package com.bachelorprojekt_backend.repository;

import com.bachelorprojekt_backend.model.StatusReading;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface StatusReadingRepository extends JpaRepository<StatusReading, UUID> {
    boolean existsByDevice_IdAndReadAtAfterAndReadAtLessThanEqualAndState_SignalStrengthGreaterThan(
            UUID deviceId, Instant after, Instant beforeOrEqual, Integer signalStrengthThreshold);

    Optional<StatusReading> findTopByDevice_IdAndReadAtLessThanEqualOrderByReadAtDesc(UUID deviceId, Instant readAt);
}
