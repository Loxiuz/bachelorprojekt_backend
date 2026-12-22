package com.bachelorprojekt_backend.dto;

import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.bachelorprojekt_backend.types.DeviceType;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;

@JsonTypeInfo(use = JsonTypeInfo.Id.DEDUCTION)
public sealed interface DeviceStatusDTO permits DigitalDoorStatusDTO, EntryPhoneStatusDTO {
    @NotNull Instant readAt();

    @NotNull Integer batteryLevel();

    @NotNull Boolean isOnline();

    DeviceType deviceType();
}
