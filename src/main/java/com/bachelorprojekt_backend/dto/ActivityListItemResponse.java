package com.bachelorprojekt_backend.dto;

import java.time.Instant;
import java.util.UUID;

public record ActivityListItemResponse(
        UUID id,
        String category,
        Instant when,
        UUID deviceId,
        String deviceName,
        String address,
        String event,
        Boolean acknowledged
) {
}

