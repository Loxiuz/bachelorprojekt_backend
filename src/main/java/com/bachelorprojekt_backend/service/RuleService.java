package com.bachelorprojekt_backend.service;

import com.bachelorprojekt_backend.alarm.AlarmScenario;
import com.bachelorprojekt_backend.alarm.HighActivityAlarm;
import com.bachelorprojekt_backend.alarm.LowBatteryAlarm;
import com.bachelorprojekt_backend.model.*;
import com.bachelorprojekt_backend.repository.DeviceEventRepository;
import com.bachelorprojekt_backend.repository.TenantAlarmRuleConfigRepository;
import com.bachelorprojekt_backend.rule.HighActivityRule;
import com.bachelorprojekt_backend.rule.LowBatteryRule;
import com.bachelorprojekt_backend.types.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;

@Slf4j
@Service
public class RuleService {
    private final TenantAlarmRuleConfigRepository tenantAlarmRuleConfigRepository;
    private final DeviceEventRepository deviceEventRepository;
    private final ObjectMapper objectMapper;
    private final AlarmService alarmService;

    public RuleService(TenantAlarmRuleConfigRepository tenantAlarmRuleConfigRepository, DeviceEventRepository deviceEventRepository,
                       ObjectMapper objectMapper, AlarmService alarmService) {
        this.tenantAlarmRuleConfigRepository = tenantAlarmRuleConfigRepository;
        this.deviceEventRepository = deviceEventRepository;
        this.objectMapper = objectMapper;
        this.alarmService = alarmService;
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
        Device device = event.getDevice();
        Tenant tenant = device.getDoor().getTenant();
        Instant openedAt = event.getOccurredAt();
        for (HighActivityRule rule : getHighActivityRulesConfig(tenant.getId(), device.getDeviceType())) {
            Instant start = openedAt.minus(rule.withinMinutes(), ChronoUnit.MINUTES);
            long openings = deviceEventRepository.countByDeviceIdAndEventTypeAndOccurredAtAfterAndOccurredAtLessThanEqual(
                    device.getId(), DeviceEventType.DOOR_OPENED, start, openedAt);
            if (openings == rule.openings()) {
                HighActivityAlarm alarm = new HighActivityAlarm(
                        RuleType.HIGH_ACTIVITY, tenant.getId(), device.getId(),
                        device.getDoor().getId(), event.getId(), rule.name(), Severity.HIGH, openedAt, openings, rule.withinMinutes());
                saveAndPublishAlarm(event, alarm);
            }
        }
    }

    public List<HighActivityRule> getHighActivityRulesConfig(UUID tenantId, DeviceType deviceType) {
        return getRulesConfig(tenantId, deviceType, RuleType.HIGH_ACTIVITY, this::toHighActivityRule);
    }

    private Optional<HighActivityRule> toHighActivityRule(JsonNode rule) {
        JsonNode condition = rule.path("ruleCondition");
        if (positiveInt(condition.get("openings")) || positiveInt(condition.get("withinMinutes"))) {
            log.warn("Invalid high activity rule: openings and withinMinutes must be positive integers");
            return Optional.empty();
        }
        return Optional.of(new HighActivityRule(ruleName(rule), condition.get("openings").intValue(),
                condition.get("withinMinutes").intValue()));
    }

    public void evaluateLowBatteryRule(DeviceEvent event, StatusReadingState currentState) {
        Device device = event.getDevice();
        Tenant tenant = device.getDoor().getTenant();
        for (LowBatteryRule rule : getLowBatteryRulesConfig(tenant.getId(), device.getDeviceType())) {
            int batteryLevel = currentState.getBatteryLevel();
            if (batteryLevel <= rule.minimumLevel()) {
                saveAndPublishAlarm(event, new LowBatteryAlarm(
                        RuleType.LOW_BATTERY, tenant.getId(), device.getId(),
                        device.getDoor().getId(), event.getId(), rule.name(), Severity.MEDIUM, event.getOccurredAt(), batteryLevel));
            }
        }
    }

    public List<LowBatteryRule> getLowBatteryRulesConfig(UUID tenantId, DeviceType deviceType) {
        return getRulesConfig(tenantId, deviceType, RuleType.LOW_BATTERY, this::toLowBatteryRule);
    }

    private Optional<LowBatteryRule> toLowBatteryRule(JsonNode rule) {
        JsonNode condition = rule.path("ruleCondition");
        if (positiveInt(condition.get("minimumLevel"))) {
            log.warn("Invalid low battery rule: minimumLevel must be a positive integer");
            return Optional.empty();
        }
        return Optional.of(new LowBatteryRule(ruleName(rule), condition.get("minimumLevel").intValue()));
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

    private void saveAndPublishAlarm(DeviceEvent event, AlarmScenario alarmScenario) {
        var savedAlarm = alarmService.saveAlarm(event, alarmScenario);
        log.info("Rule type of alarm to be saved: {}", savedAlarm.getType()); // Log for testing purposes
        alarmService.send(alarmScenario);
        alarmService.publishCreated(savedAlarm.getId());
    }

    private <R> List<R> getRulesConfig(UUID tenantId, DeviceType deviceType, RuleType ruleType,
                                       Function<JsonNode, Optional<R>> mapper) {
        JsonNode rules = getRulesArray(tenantId);
        if (rules == null) {
            return List.of();
        }

        List<R> result = new ArrayList<>();
        for (JsonNode rule : rules) {
            if (!ruleType.name().equals(rule.path("ruleType").asString()) ||
                    !deviceType.name().equals(rule.path("deviceType").asString())) {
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


    private String ruleName(JsonNode rule) {
        String name = rule.path("name").asString();
        if (name != null && !name.isBlank()) {
            return name;
        }
        return rule.path("ruleName").asString();
    }

    private TenantAlarmRuleConfig getConfig(UUID tenantId) {
        TenantAlarmRuleConfig config = tenantAlarmRuleConfigRepository.findById(tenantId).orElse(null);
        if (config == null || config.getRuleConfig() == null) {
            log.warn("No rule configuration for tenant {}", tenantId);
            return null;
        }
        return config;
    }


    private boolean positiveInt(JsonNode value) {
        return value == null || !value.isIntegralNumber() || !value.canConvertToInt() || value.intValue() <= 0;
    }
}
