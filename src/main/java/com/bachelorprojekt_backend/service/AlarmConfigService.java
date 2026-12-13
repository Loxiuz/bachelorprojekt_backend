package com.bachelorprojekt_backend.service;

import com.bachelorprojekt_backend.dto.UpdateAlarmConfigNotificationTypeRequest;
import com.bachelorprojekt_backend.model.AlarmConfig;
import com.bachelorprojekt_backend.model.TenantAlarmRuleConfig;
import com.bachelorprojekt_backend.repository.TenantAlarmRuleConfigRepository;
import com.bachelorprojekt_backend.types.NotificationType;
import com.bachelorprojekt_backend.types.Severity;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
public class AlarmConfigService {
    private final TenantAlarmRuleConfigRepository tenantAlarmRuleConfigRepository;
    private final ObjectMapper objectMapper;
    private final TenantAccessService tenantAccessService;

    public AlarmConfigService(TenantAlarmRuleConfigRepository tenantAlarmRuleConfigRepository, ObjectMapper objectMapper, TenantAccessService tenantAccessService) {
        this.tenantAlarmRuleConfigRepository = tenantAlarmRuleConfigRepository;
        this.objectMapper = objectMapper;
        this.tenantAccessService = tenantAccessService;
    }

    public void updateNotificationType(UpdateAlarmConfigNotificationTypeRequest request) {
        if (request == null || request.ruleId() == null || request.notificationType() == null || request.ruleId().isEmpty()) {
            throw new IllegalArgumentException("ruleId and notificationType are required");
        }
        UUID tenantId = tenantAccessService.getCurrentTenantId();
        TenantAlarmRuleConfig config = getConfig(tenantId);
        if (config == null) {
            throw new IllegalArgumentException("No alarm configuration for tenant " + tenantId);
        }
        JsonNode root = readAlarmRoot(config, tenantId);
        if (root == null) {
            throw new IllegalArgumentException("Invalid alarm configuration JSON for tenant " + tenantId);
        }
        ArrayNode alarms = alarmsArrayFromRoot(root, tenantId);
        if (alarms == null) {
            throw new IllegalArgumentException("Invalid alarm configuration for tenant " + tenantId + ": alarms must be an array");
        }

        String requestRuleId = request.ruleId();
        ObjectNode targetAlarm = null;
        for (JsonNode alarm : alarms) {
            if (requestRuleId.equals(alarm.path("ruleId").asString(null)) && alarm instanceof ObjectNode objectNode) {
                targetAlarm = objectNode;
                break;
            }
        }
        if (targetAlarm == null) {
            throw new IllegalArgumentException("Alarm rule not found for tenant " + tenantId + " and ruleId " + request.ruleId());
        }

        JsonNode notificationTypesNode = targetAlarm.get("notificationTypes");
        ArrayNode notificationTypes;
        if (notificationTypesNode == null || notificationTypesNode.isNull()) {
            notificationTypes = objectMapper.createArrayNode();
            targetAlarm.set("notificationTypes", notificationTypes);
        } else if (notificationTypesNode instanceof ArrayNode arrayNode) {
            notificationTypes = arrayNode;
        } else {
            throw new IllegalArgumentException("Invalid alarm configuration for tenant " + tenantId + ": notificationTypes must be an array");
        }

        String notificationType = request.notificationType().name();
        boolean exists = false;
        int existingIndex = -1;
        for (int i = 0; i < notificationTypes.size(); i++) {
            if (notificationType.equals(notificationTypes.get(i).asString())) {
                exists = true;
                existingIndex = i;
                break;
            }
        }

        if (exists) {
            notificationTypes.remove(existingIndex);
        } else {
            notificationTypes.add(notificationType);
        }

        try {
            config.setAlarmConfig(objectMapper.writeValueAsString(root));
        } catch (JacksonException e) {
            throw new IllegalArgumentException("Failed to update alarm configuration for tenant " + tenantId, e);
        }
        tenantAlarmRuleConfigRepository.save(config);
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
        List<NotificationType> notificationTypes = new ArrayList<>();
        for (JsonNode notificationType : alarm.get("notificationTypes")) {
            notificationTypes.add(NotificationType.valueOf(notificationType.asString()));
        }
        return new AlarmConfig(ruleId, Severity.valueOf(severity), notificationTypes);
    }

    public JsonNode getAlarmsArray(UUID tenantId) {
        TenantAlarmRuleConfig config = getConfig(tenantId);
        if (config == null) {
            return null;
        }

        JsonNode root = readAlarmRoot(config, tenantId);
        if (root == null) {
            return null;
        }
        return alarmsArrayFromRoot(root, tenantId);
    }

    private TenantAlarmRuleConfig getConfig(UUID tenantId) {
        TenantAlarmRuleConfig config = tenantAlarmRuleConfigRepository.findById(tenantId).orElse(null);
        if (config == null || config.getAlarmConfig() == null) {
            log.warn("No alarm configuration for tenant {}", tenantId);
            return null;
        }
        return config;
    }

    private JsonNode readAlarmRoot(TenantAlarmRuleConfig config, UUID tenantId) {
        try {
            return objectMapper.readTree(config.getAlarmConfig());
        } catch (JacksonException e) {
            log.warn("Invalid alarm configuration JSON for tenant {}", tenantId, e);
            return null;
        }
    }

    private ArrayNode alarmsArrayFromRoot(JsonNode root, UUID tenantId) {
        JsonNode alarms = root == null ? null : root.get("alarms");
        if (!(alarms instanceof ArrayNode alarmsArray)) {
            log.warn("Invalid alarm configuration for tenant {}: alarms must be an array", tenantId);
            return null;
        }
        return alarmsArray;
    }
}
