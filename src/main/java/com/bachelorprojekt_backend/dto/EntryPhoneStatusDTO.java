package com.bachelorprojekt_backend.dto;

import com.bachelorprojekt_backend.types.DeviceType;
import com.bachelorprojekt_backend.types.EntryPhoneStatus;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;

public record EntryPhoneStatusDTO(
        @NotNull Instant readAt,
        @NotNull @Min(0) @Max(100) Integer batteryLevel,
        @NotNull Boolean isOnline,
        @NotNull Integer signalStrength,
        @NotNull EntryPhoneStatus status
        ) implements DeviceStatusDTO {
    @Override
    public DeviceType deviceType() {
        return DeviceType.ENTRY_PHONE;
    }
}
