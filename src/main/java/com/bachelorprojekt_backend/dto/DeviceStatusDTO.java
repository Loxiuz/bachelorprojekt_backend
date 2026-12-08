package com.bachelorprojekt_backend.dto;

import com.fasterxml.jackson.annotation.JsonTypeInfo;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;

@JsonTypeInfo(use = JsonTypeInfo.Id.DEDUCTION)
public sealed interface DeviceStatusDTO permits DigitalDoorStatusDTO {
    @NotNull Instant readAt();

    @NotNull Integer batteryLevel();

    @NotNull Boolean isOnline();
}
