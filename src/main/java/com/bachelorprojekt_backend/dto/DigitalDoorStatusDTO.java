package com.bachelorprojekt_backend.dto;

import com.bachelorprojekt_backend.types.DeviceType;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;

public record DigitalDoorStatusDTO(
        @NotNull Instant readAt,
        @NotNull @Min(0) @Max(100) Integer batteryLevel,
        @NotNull Boolean isOnline,
        @NotNull Boolean locked,
        @NotNull Boolean doorOpen
) implements DeviceStatusDTO {
    @Override
    public DeviceType deviceType() {
        return DeviceType.DIGITAL_DOOR;
    }
}
