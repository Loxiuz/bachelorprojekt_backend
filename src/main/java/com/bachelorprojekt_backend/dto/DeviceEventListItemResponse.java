package com.bachelorprojekt_backend.dto;

import java.time.Instant;
import java.util.UUID;

public record DeviceEventListItemResponse(
        UUID id,
        String where,
        Instant when,
        String scenario
) {
}
