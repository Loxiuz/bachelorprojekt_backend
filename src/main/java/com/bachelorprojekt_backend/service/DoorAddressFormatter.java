package com.bachelorprojekt_backend.service;

import com.bachelorprojekt_backend.model.Door;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class DoorAddressFormatter {
    public String format(Door door) {
        String name = trimToNull(door.getName());
        String location = trimToNull(door.getLocation());

        if (name != null && location != null) {
            return name + " (" + location + ")";
        }
        if (name != null) {
            return name;
        }
        if (location != null) {
            return location;
        }

        log.warn("Door {} has neither name nor location", door.getId());
        throw new IllegalStateException("Door " + door.getId() + " has neither name nor location");
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}

