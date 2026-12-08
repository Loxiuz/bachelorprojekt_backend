package com.bachelorprojekt_backend.service.rule_evaluator;

import com.bachelorprojekt_backend.alarm.LowBatteryAlarm;
import com.bachelorprojekt_backend.model.Device;
import com.bachelorprojekt_backend.model.DeviceEvent;
import com.bachelorprojekt_backend.model.StatusReadingState;
import com.bachelorprojekt_backend.rule.LowBatteryRule;
import com.bachelorprojekt_backend.service.RuleService;
import com.bachelorprojekt_backend.types.DeviceType;
import com.bachelorprojekt_backend.types.RuleType;
import com.bachelorprojekt_backend.types.Severity;
import tools.jackson.databind.JsonNode;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Slf4j
public class LowBatteryRuleEvaluator {
    private final RuleService ruleService;

    public LowBatteryRuleEvaluator(RuleService ruleService) {
        this.ruleService = ruleService;
    }

    public void evaluate(DeviceEvent event, StatusReadingState currentState) {
        Device device = event.getDevice();
        UUID tenantId = device.getDoor().getTenant().getId();
        for (LowBatteryRule rule : getRulesConfig(tenantId, device.getDeviceType())) {
            int batteryLevel = currentState.getBatteryLevel();
            if (batteryLevel <= rule.minimumLevel()) {
                ruleService.saveAndPublishAlarm(event, new LowBatteryAlarm(
                        RuleType.LOW_BATTERY, tenantId, device.getId(),
                        device.getDoor().getId(), event.getId(), rule.name(), Severity.MEDIUM, event.getOccurredAt(), batteryLevel));
            }
        }
    }

    public List<LowBatteryRule> getRulesConfig(UUID tenantId, DeviceType deviceType) {
        return ruleService.getRulesConfig(tenantId, deviceType, RuleType.LOW_BATTERY, this::toLowBatteryRule);
    }

    private Optional<LowBatteryRule> toLowBatteryRule(JsonNode rule) {
        JsonNode condition = rule.path("ruleCondition");
        if (ruleService.positiveInt(condition.get("minimumLevel"))) {
            log.warn("Invalid low battery rule: minimumLevel must be a positive integer");
            return Optional.empty();
        }
        return Optional.of(new LowBatteryRule(ruleService.ruleName(rule), condition.get("minimumLevel").intValue()));
    }
}
