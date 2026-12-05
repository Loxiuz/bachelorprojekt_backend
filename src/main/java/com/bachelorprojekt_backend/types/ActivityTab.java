package com.bachelorprojekt_backend.types;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Locale;

public enum ActivityTab {
    ALL,
    EVENTS,
    MONITORING,
    OPENINGS;

    public static ActivityTab from(String value) {
        if (value == null || value.isBlank()) {
            return ALL;
        }

        String normalized = value.trim().toLowerCase(Locale.ROOT);
        return switch (normalized) {
            case "all", "alle" -> ALL;
            case "events", "hændelser", "haendelser" -> EVENTS;
            case "monitoring", "overvågning", "overvaagning" -> MONITORING;
            case "openings", "åbninger", "aabninger" -> OPENINGS;
            default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Unsupported tab filter: " + value);
        };
    }
}

