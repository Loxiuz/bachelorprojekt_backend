package com.bachelorprojekt_backend.service.rule_evaluator;

import com.bachelorprojekt_backend.alarm.HighActivityAlarm;
import com.bachelorprojekt_backend.model.Device;
import com.bachelorprojekt_backend.model.DeviceEvent;
import com.bachelorprojekt_backend.repository.DeviceEventRepository;
import com.bachelorprojekt_backend.rule.HighActivityRule;
import com.bachelorprojekt_backend.service.RuleService;
import com.bachelorprojekt_backend.types.DeviceEventType;
import com.bachelorprojekt_backend.types.DeviceType;
import com.bachelorprojekt_backend.types.RuleType;
import com.bachelorprojekt_backend.types.Severity;
import tools.jackson.databind.JsonNode;
import lombok.extern.slf4j.Slf4j;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Slf4j
public class HighActivityRuleEvaluator {
    private final RuleService ruleService;
    private final DeviceEventRepository deviceEventRepository;

    public HighActivityRuleEvaluator(RuleService ruleService, DeviceEventRepository deviceEventRepository) {
        this.ruleService = ruleService;
        this.deviceEventRepository = deviceEventRepository;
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
                HighActivityAlarm alarm = new HighActivityAlarm(
                        RuleType.HIGH_ACTIVITY, tenantId, device.getId(),
                        device.getDoor().getId(), event.getId(), rule.name(), Severity.HIGH, openedAt, openings, rule.withinMinutes());
                ruleService.saveAndPublishAlarm(event, alarm);
            }
        }
    }

    public List<HighActivityRule> getRulesConfig(UUID tenantId, DeviceType deviceType) {
        return ruleService.getRulesConfig(tenantId, deviceType, RuleType.HIGH_ACTIVITY, this::toHighActivityRule);
    }

    private Optional<HighActivityRule> toHighActivityRule(JsonNode rule) {
        JsonNode condition = rule.path("ruleCondition");
        if (ruleService.positiveInt(condition.get("openings")) ||
                ruleService.positiveInt(condition.get("withinMinutes"))) {
            log.warn("Invalid high activity rule: openings and withinMinutes must be positive integers");
            return Optional.empty();
        }
        return Optional.of(new HighActivityRule(ruleService.ruleName(rule), condition.get("openings").intValue(),
                condition.get("withinMinutes").intValue()));
    }
}
