package com.bachelorprojekt_backend.service;

import com.bachelorprojekt_backend.model.AlarmConfig;
import com.bachelorprojekt_backend.model.TenantAlarmRuleConfig;
import com.bachelorprojekt_backend.repository.TenantAlarmRuleConfigRepository;
import com.bachelorprojekt_backend.types.Severity;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
public class AlarmConfigService {
    private final TenantAlarmRuleConfigRepository tenantAlarmRuleConfigRepository;
    private final ObjectMapper objectMapper;

    public AlarmConfigService(TenantAlarmRuleConfigRepository tenantAlarmRuleConfigRepository, ObjectMapper objectMapper) {
        this.tenantAlarmRuleConfigRepository = tenantAlarmRuleConfigRepository;
        this.objectMapper = objectMapper;
    }

    public List<AlarmConfig> getAlarmsConfig(UUID tenantId) {
        JsonNode alarms = getAlarmsArray(tenantId);
        if (alarms == null) {
            return List.of();
        }

        List<AlarmConfig> result = new ArrayList<>();
        for (JsonNode alarm : alarms) {
            result.add(toAlarmConfig(alarm));
        }
        return result;
    }

    private AlarmConfig toAlarmConfig(JsonNode alarm) {
        String ruleId = alarm.get("ruleId").asString();
        String severity = alarm.get("severity").asString();
        List<String> notificationTypes = new ArrayList<>();
        for (JsonNode notificationType : alarm.get("notificationTypes")) {
            notificationTypes.add(notificationType.asString());
        }
        return new AlarmConfig(ruleId, Severity.valueOf(severity), notificationTypes);
    }

    public JsonNode getAlarmsArray(UUID tenantId) {
        TenantAlarmRuleConfig config = getConfig(tenantId);
        if (config == null) {
            return null;
        }

        JsonNode root;
        try {
            root = objectMapper.readTree(config.getAlarmConfig());
        } catch (JacksonException e) {
            log.warn("Invalid alarm configuration JSON for tenant {}", tenantId, e);
            return null;
        }

        JsonNode alarms = root == null ? null : root.get("alarms");
        if (alarms == null || !alarms.isArray()) {
            log.warn("Invalid alarm configuration for tenant {}: alarms must be an array", tenantId);
            return null;
        }

        return alarms;
    }

    private TenantAlarmRuleConfig getConfig(UUID tenantId) {
        TenantAlarmRuleConfig config = tenantAlarmRuleConfigRepository.findById(tenantId).orElse(null);
        if (config == null || config.getAlarmConfig() == null) {
            log.warn("No alarm configuration for tenant {}", tenantId);
            return null;
        }
        return config;
    }
}
