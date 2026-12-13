package com.bachelorprojekt_backend.alarm;

import com.bachelorprojekt_backend.types.RuleType;
import com.bachelorprojekt_backend.types.Severity;

import java.time.Instant;
import java.util.UUID;

public interface AlarmScenario {
    RuleType ruleType();
    Severity alarmSeverity();
    UUID tenantId();
    UUID deviceId();
    UUID doorId();
    UUID deviceEventId();
    String ruleId();
    String ruleName();
    Instant occurredAt();
}
