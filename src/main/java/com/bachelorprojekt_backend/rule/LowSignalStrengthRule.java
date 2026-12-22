package com.bachelorprojekt_backend.rule;

public record LowSignalStrengthRule (String ruleId, String name, Integer signalStrengthThreshold, Integer durationMinutes) {
}
