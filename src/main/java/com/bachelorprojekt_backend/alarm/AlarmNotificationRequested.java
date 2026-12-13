package com.bachelorprojekt_backend.alarm;

import com.bachelorprojekt_backend.types.RuleType;
import com.bachelorprojekt_backend.types.Severity;

import java.time.Instant;
import java.util.UUID;

public record AlarmNotificationRequested(
        UUID alarmId,
        UUID tenantId,
        UUID deviceEventId,
        String ruleId,
        String ruleName,
        RuleType ruleType,
        Severity severity,
        Instant occurredAt,
        UUID deviceId,
        UUID doorId
) {
}
