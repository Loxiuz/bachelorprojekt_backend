package com.bachelorprojekt_backend.dto;

import jakarta.persistence.Embedded;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
public class  CurrentStatusResponse {
    @Setter
    UUID doorId;
    @Embedded
    CurrentStatusDeviceResponse entryPhoneStatus;
    @Embedded
    CurrentStatusDeviceResponse digitalDoorStatus;

    public void setDigitalDoorStatus(UUID deviceId, DigitalDoorStatusDTO digitalDoorStatus) {
        this.digitalDoorStatus = new CurrentStatusDeviceResponse(deviceId, digitalDoorStatus);
    }

    public void setEntryPhoneStatus(UUID deviceId, EntryPhoneStatusDTO entryPhoneStatus) {
        this.entryPhoneStatus = new CurrentStatusDeviceResponse(deviceId, entryPhoneStatus);
    }
}
