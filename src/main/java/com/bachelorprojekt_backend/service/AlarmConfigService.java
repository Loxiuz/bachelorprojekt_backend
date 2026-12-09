package com.bachelorprojekt_backend.service;

import com.bachelorprojekt_backend.model.TenantAlarmRuleConfig;
import com.bachelorprojekt_backend.repository.TenantAlarmRuleConfigRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;

@Slf4j
@Service
public class AlarmConfigService {
    private final TenantAlarmRuleConfigRepository tenantAlarmRuleConfigRepository;
    private final ObjectMapper objectMapper;

    public AlarmConfigService(TenantAlarmRuleConfigRepository tenantAlarmRuleConfigRepository, ObjectMapper objectMapper) {
        this.tenantAlarmRuleConfigRepository = tenantAlarmRuleConfigRepository;
        this.objectMapper = objectMapper;
    }

    public <A> List<A> getAlarmsConfig(UUID tenantId, Function<JsonNode, Optional<A>> mapper) {
        JsonNode alarms = getAlarmsArray(tenantId);
        if (alarms == null) {
            return List.of();
        }

        List<A> result = new ArrayList<>();
        for (JsonNode alarm : alarms) {
            mapper.apply(alarm).ifPresent(result::add);
        }
        return result;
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
