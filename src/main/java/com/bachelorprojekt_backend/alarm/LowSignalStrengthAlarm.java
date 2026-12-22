package com.bachelorprojekt_backend.alarm;

import com.bachelorprojekt_backend.types.RuleType;
import com.bachelorprojekt_backend.types.Severity;

import java.time.Instant;
import java.util.UUID;

public record LowSignalStrengthAlarm(
        RuleType type,
        UUID tenantId,
        UUID deviceId,
        UUID doorId,
        UUID deviceEventId,
        String ruleId,
        String ruleName,
        Severity severity,
        Instant occurredAt,
        int signalStrength,
        int signalStrengthThreshold,
        int durationMinutes
) implements AlarmScenario {
    @Override
    public RuleType ruleType() {
        return type;
    }

    @Override
    public Severity alarmSeverity() {
        return severity;
    }
}
