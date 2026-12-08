package com.bachelorprojekt_backend.service;

import com.bachelorprojekt_backend.alarm.AlarmScenario;
import com.bachelorprojekt_backend.model.Device;
import com.bachelorprojekt_backend.model.DeviceEvent;
import com.bachelorprojekt_backend.model.StatusReadingState;
import com.bachelorprojekt_backend.model.TenantAlarmRuleConfig;
import com.bachelorprojekt_backend.repository.DeviceEventRepository;
import com.bachelorprojekt_backend.repository.TenantAlarmRuleConfigRepository;
import com.bachelorprojekt_backend.rule.HighActivityRule;
import com.bachelorprojekt_backend.rule.LowBatteryRule;
import com.bachelorprojekt_backend.service.rule_evaluator.HighActivityRuleEvaluator;
import com.bachelorprojekt_backend.service.rule_evaluator.LowBatteryRuleEvaluator;
import com.bachelorprojekt_backend.types.DeviceType;
import com.bachelorprojekt_backend.types.RuleType;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.JsonNode;
import tools.jackson.core.JacksonException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;

@Slf4j
@Service
public class RuleService {
    private final HighActivityRuleEvaluator highActivityRuleEvaluator;
    private final LowBatteryRuleEvaluator lowBatteryRuleEvaluator;
    private final AlarmService alarmService;
    private final TenantAlarmRuleConfigRepository tenantAlarmRuleConfigRepository;
    private final ObjectMapper objectMapper;

    public RuleService(DeviceEventRepository deviceEventRepository, AlarmService alarmService,
                       TenantAlarmRuleConfigRepository tenantAlarmRuleConfigRepository, ObjectMapper objectMapper) {
        this.alarmService = alarmService;
        this.tenantAlarmRuleConfigRepository = tenantAlarmRuleConfigRepository;
        this.objectMapper = objectMapper;
        this.highActivityRuleEvaluator = new HighActivityRuleEvaluator(this, deviceEventRepository);
        this.lowBatteryRuleEvaluator = new LowBatteryRuleEvaluator(this);
    }

    public void evaluateEventAndState(DeviceEvent event, StatusReadingState currentState) {
        Device device = event.getDevice();
        if (device.getDoor() == null || device.getDoor().getTenant() == null) {
            log.warn("Cannot evaluate high activity for device {}: tenant or door missing", device.getId());
            return;
        }

        evaluateHighActivityRule(event);
        evaluateLowBatteryRule(event, currentState);
//        evaluateDeviceErrorRule(event);
//        evaluateDoorOpenTooLongRule(event);
//        evaluateDeviceOfflineRule(event);
    }

    public void evaluateHighActivityRule(DeviceEvent event) {
        highActivityRuleEvaluator.evaluate(event);
    }

    public List<HighActivityRule> getHighActivityRulesConfig(UUID tenantId, DeviceType deviceType) {
        return highActivityRuleEvaluator.getRulesConfig(tenantId, deviceType);
    }

    public void evaluateLowBatteryRule(DeviceEvent event, StatusReadingState currentState) {
        lowBatteryRuleEvaluator.evaluate(event, currentState);
    }

    public List<LowBatteryRule> getLowBatteryRulesConfig(UUID tenantId, DeviceType deviceType) {
        return lowBatteryRuleEvaluator.getRulesConfig(tenantId, deviceType);
    }

    public void evaluateDoorOpenTooLongRule(DeviceEvent event){
        //TODO: Burde blive implementeret, men er ikke prioriteret
    }

    public void evaluateDeviceOfflineRule(DeviceEvent event) {
        //TODO: Burde blive implementeret, men er ikke prioriteret
    }

    public void evaluateDeviceErrorRule(DeviceEvent event) {
        //TODO: Burde blive implementeret, men er ikke prioriteret
    }

    public void saveAndPublishAlarm(DeviceEvent event, AlarmScenario alarmScenario) {
        var savedAlarm = alarmService.saveAlarm(event, alarmScenario);
        log.info("Rule type of alarm to be saved: {}", savedAlarm.getType()); // Log for testing purposes
        alarmService.send(alarmScenario);
        alarmService.publishCreated(savedAlarm.getId());
    }

    public <R> List<R> getRulesConfig(UUID tenantId, DeviceType deviceType, RuleType ruleType,
                                       Function<JsonNode, Optional<R>> mapper) {
        JsonNode rules = getRulesArray(tenantId);
        if (rules == null) {
            return List.of();
        }

        List<R> result = new ArrayList<>();
        for (JsonNode rule : rules) {
            if (!ruleType.name().equals(rule.path("ruleType").asText()) ||
                    !deviceType.name().equals(rule.path("deviceType").asText())) {
                continue;
            }
            mapper.apply(rule).ifPresent(result::add);
        }
        return result;
    }

    private JsonNode getRulesArray(UUID tenantId) {
        TenantAlarmRuleConfig config = getConfig(tenantId);
        if (config == null) {
            return null;
        }
        JsonNode root;
        try {
            root = objectMapper.readTree(config.getRuleConfig());
        } catch (JacksonException e) {
            log.warn("Invalid rule configuration JSON for tenant {}", tenantId, e);
            return null;
        }
        JsonNode rules = root == null ? null : root.get("rules");
        if (rules == null || !rules.isArray()) {
            log.warn("Invalid rule configuration for tenant {}: rules must be an array", tenantId);
            return null;
        }
        return rules;
    }


    public String ruleName(JsonNode rule) {
        String name = rule.path("name").asText();
        if (name != null && !name.isBlank()) {
            return name;
        }
        return rule.path("ruleName").asText();
    }

    private TenantAlarmRuleConfig getConfig(UUID tenantId) {
        TenantAlarmRuleConfig config = tenantAlarmRuleConfigRepository.findById(tenantId).orElse(null);
        if (config == null || config.getRuleConfig() == null) {
            log.warn("No rule configuration for tenant {}", tenantId);
            return null;
        }
        return config;
    }


    public boolean positiveInt(JsonNode value) {
        return value == null || !value.isIntegralNumber() || !value.canConvertToInt() || value.intValue() <= 0;
    }
}
