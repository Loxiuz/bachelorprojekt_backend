package com.bachelorprojekt_backend.model;

import com.bachelorprojekt_backend.types.DeviceType;
import com.bachelorprojekt_backend.types.EntryPhoneStatus;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Embeddable
public class StatusReadingState {
    private Integer batteryLevel;
    private Integer signalStrength;
    @Enumerated(EnumType.STRING)
    private DeviceType deviceType;
    private Boolean isOnline;
    private Boolean locked;
    private Boolean doorOpen;
    private EntryPhoneStatus entryPhoneStatus;

    public StatusReadingState(Integer batteryLevel, Boolean locked, Boolean doorOpen, Boolean isOnline) {
        this.batteryLevel = batteryLevel;
        this.deviceType = DeviceType.DIGITAL_DOOR;
        this.locked = locked;
        this.doorOpen = doorOpen;
        this.isOnline = isOnline;
    }

    public static StatusReadingState fromDigitalDoor(Integer batteryLevel, Boolean locked, Boolean doorOpen, Boolean isOnline) {
        return new StatusReadingState(batteryLevel, locked, doorOpen, isOnline);
    }

    public static StatusReadingState fromEntryPhone(Integer batteryLevel, Boolean isOnline, Integer signalStrength, EntryPhoneStatus entryPhoneStatus) {
        StatusReadingState state = new StatusReadingState();
        state.batteryLevel = batteryLevel;
        state.signalStrength = signalStrength;
        state.deviceType = DeviceType.ENTRY_PHONE;
        state.isOnline = isOnline;
        state.entryPhoneStatus = entryPhoneStatus;
        return state;
    }
}
