package com.bachelorprojekt_backend.service.rule_evaluator;

import com.bachelorprojekt_backend.alarm.LowBatteryAlarm;
import com.bachelorprojekt_backend.model.AlarmConfig;
import com.bachelorprojekt_backend.model.Device;
import com.bachelorprojekt_backend.model.DeviceEvent;
import com.bachelorprojekt_backend.model.StatusReadingState;
import com.bachelorprojekt_backend.rule.LowBatteryRule;
import com.bachelorprojekt_backend.service.AlarmConfigService;
import com.bachelorprojekt_backend.service.AlarmService;
import com.bachelorprojekt_backend.service.RuleConfigService;
import com.bachelorprojekt_backend.types.DeviceType;
import com.bachelorprojekt_backend.types.RuleType;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Component
public class LowBatteryRuleEvaluator {
    private final RuleConfigService ruleConfigService;
    private final AlarmConfigService alarmConfigService;
    private final AlarmService alarmService;

    public LowBatteryRuleEvaluator(RuleConfigService ruleConfigService, AlarmConfigService alarmConfigService, AlarmService alarmService) {
        this.ruleConfigService = ruleConfigService;
        this.alarmConfigService = alarmConfigService;
        this.alarmService = alarmService;
    }

    public void evaluate(DeviceEvent event, StatusReadingState currentState) {
        Device device = event.getDevice();
        UUID tenantId = device.getDoor().getTenant().getId();
        for (LowBatteryRule rule : getRulesConfig(tenantId, device.getDeviceType())) {
            int batteryLevel = currentState.getBatteryLevel();
            if (batteryLevel <= rule.minimumLevel()) {
                for(AlarmConfig alarmConfig : getAlarmsConfig(tenantId)) {
                    if (alarmConfig.getRuleId().equals(rule.ruleId())) {
                        LowBatteryAlarm alarm = new LowBatteryAlarm(
                                RuleType.LOW_BATTERY, tenantId, device.getId(),
                                device.getDoor().getId(), event.getId(), rule.ruleId(), rule.name(),
                                alarmConfig.getSeverity(), event.getOccurredAt(), batteryLevel);
                        var savedAlarm = alarmService.saveAlarm(event, alarm);
                        log.info("Rule type of alarm to be saved: {}", savedAlarm.getType()); // Log for testing purposes
                        alarmService.send(alarm);
                        alarmService.publishCreated(savedAlarm.getId());
                    }
                }
            }
        }
    }

    public List<LowBatteryRule> getRulesConfig(UUID tenantId, DeviceType deviceType) {
        return ruleConfigService.getRulesConfig(tenantId, deviceType, RuleType.LOW_BATTERY, this::toLowBatteryRule);
    }

    public List<AlarmConfig> getAlarmsConfig(UUID tenantId) {
        return alarmConfigService.getAlarmsConfig(tenantId);
    }

    private Optional<LowBatteryRule> toLowBatteryRule(JsonNode rule) {
        String ruleId = ruleConfigService.ruleId(rule);
        if (ruleId == null || ruleId.isBlank()) {
            log.warn("Invalid low battery rule: RuleId must be set");
            return Optional.empty();
        }
        JsonNode condition = rule.path("ruleCondition");
        if (positiveInt(condition.get("minimumLevel"))) {
            log.warn("Invalid low battery rule: minimumLevel must be a positive integer");
            return Optional.empty();
        }
        return Optional.of(new LowBatteryRule(ruleId, ruleConfigService.ruleName(rule), condition.get("minimumLevel").intValue()));
    }

    private boolean positiveInt(JsonNode value) {
        return value == null || !value.isIntegralNumber() || !value.canConvertToInt() || value.intValue() <= 0;
    }
}
