package com.bachelorprojekt_backend.service.rule_evaluator;

import com.bachelorprojekt_backend.alarm.HighActivityAlarm;
import com.bachelorprojekt_backend.model.AlarmConfig;
import com.bachelorprojekt_backend.model.Device;
import com.bachelorprojekt_backend.model.DeviceEvent;
import com.bachelorprojekt_backend.repository.DeviceEventRepository;
import com.bachelorprojekt_backend.rule.HighActivityRule;
import com.bachelorprojekt_backend.service.AlarmConfigService;
import com.bachelorprojekt_backend.service.AlarmService;
import com.bachelorprojekt_backend.service.RuleConfigService;
import com.bachelorprojekt_backend.types.DeviceEventType;
import com.bachelorprojekt_backend.types.DeviceType;
import com.bachelorprojekt_backend.types.RuleType;
import com.bachelorprojekt_backend.types.Severity;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Component
public class HighActivityRuleEvaluator {
    private final DeviceEventRepository deviceEventRepository;
    private final RuleConfigService ruleConfigService;
    private final AlarmConfigService alarmConfigService;
    private final AlarmService alarmService;

    public HighActivityRuleEvaluator(DeviceEventRepository deviceEventRepository,
                                     RuleConfigService ruleConfigService,
                                     AlarmConfigService alarmConfigService,
                                     AlarmService alarmService) {
        this.deviceEventRepository = deviceEventRepository;
        this.ruleConfigService = ruleConfigService;
        this.alarmService = alarmService;
        this.alarmConfigService = alarmConfigService;
    }

    public void evaluate(DeviceEvent event) {
        Device device = event.getDevice();
        Instant openedAt = event.getOccurredAt();
        UUID tenantId = device.getDoor().getTenant().getId();
        for (HighActivityRule rule : getRulesConfig(tenantId, device.getDeviceType())) {
            Instant start = openedAt.minus(rule.withinMinutes(), ChronoUnit.MINUTES);
            long openings = deviceEventRepository.countByDeviceIdAndEventTypeAndOccurredAtAfterAndOccurredAtLessThanEqual(
                    device.getId(), DeviceEventType.DOOR_OPENED, start, openedAt);
            if (openings == rule.openings()) {
                for(AlarmConfig alarmConfig : alarmConfigService.getAlarmsConfig(tenantId)) {
                    if (alarmConfig.getRuleId().equals(rule.ruleId())) {
                        HighActivityAlarm alarm = new HighActivityAlarm(
                                RuleType.HIGH_ACTIVITY, tenantId, device.getId(),
                                device.getDoor().getId(), event.getId(), rule.ruleId(), rule.name(), alarmConfig.getSeverity(), openedAt, openings, rule.withinMinutes());
                        var savedAlarm = alarmService.saveAlarm(event, alarm);
                        log.info("Rule type of alarm to be saved: {}", savedAlarm.getType()); // Log for testing purposes
                        alarmService.send(alarm);
                        alarmService.publishNotificationRequested(savedAlarm.getId(), alarm);
                    }
                }
            }
        }
    }

    public List<HighActivityRule> getRulesConfig(UUID tenantId, DeviceType deviceType) {
        return ruleConfigService.getRulesConfig(tenantId, deviceType, RuleType.HIGH_ACTIVITY, this::toHighActivityRule);
    }

    private Optional<HighActivityRule> toHighActivityRule(JsonNode rule) {
        String ruleId = ruleConfigService.ruleId(rule);
        if (ruleId == null || ruleId.isBlank()) {
            log.warn("Invalid high activity rule: RuleId must be set");
            return Optional.empty();
        }
        JsonNode condition = rule.path("ruleCondition");
        if (positiveInt(condition.get("openings")) ||
                positiveInt(condition.get("withinMinutes"))) {
            log.warn("Invalid high activity rule: openings and withinMinutes must be positive integers");
            return Optional.empty();
        }
        return Optional.of(new HighActivityRule(ruleId, ruleConfigService.ruleName(rule), condition.get("openings").intValue(),
                condition.get("withinMinutes").intValue()));
    }

    private boolean positiveInt(JsonNode value) {
        return value == null || !value.isIntegralNumber() || !value.canConvertToInt() || value.intValue() <= 0;
    }
}
