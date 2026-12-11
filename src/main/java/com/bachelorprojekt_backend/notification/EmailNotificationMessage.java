package com.bachelorprojekt_backend.notification;

import com.bachelorprojekt_backend.types.RuleType;
import com.bachelorprojekt_backend.types.Severity;

import java.io.Serializable;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record EmailNotificationMessage(
        UUID alarmId,
        UUID tenantId,
        UUID deviceEventId,
        String ruleId,
        String ruleName,
        RuleType ruleType,
        Severity severity,
        Instant occurredAt,
        UUID deviceId,
        UUID doorId,
        List<String> recipients
) implements Serializable {
}
