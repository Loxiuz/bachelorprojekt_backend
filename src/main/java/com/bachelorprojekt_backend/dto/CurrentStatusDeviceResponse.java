package com.bachelorprojekt_backend.dto;

import jakarta.persistence.Embeddable;

import java.util.UUID;

@Embeddable
public record CurrentStatusDeviceResponse(UUID deviceId, DeviceStatusDTO deviceStatus) {
}
