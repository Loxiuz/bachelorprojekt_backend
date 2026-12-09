package com.bachelorprojekt_backend.service;

import com.bachelorprojekt_backend.model.TenantAlarmRuleConfig;
import com.bachelorprojekt_backend.repository.TenantAlarmRuleConfigRepository;
import com.bachelorprojekt_backend.types.DeviceType;
import com.bachelorprojekt_backend.types.RuleType;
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
public class RuleConfigService {
    private final TenantAlarmRuleConfigRepository tenantAlarmRuleConfigRepository;
    private final ObjectMapper objectMapper;

    public RuleConfigService(TenantAlarmRuleConfigRepository tenantAlarmRuleConfigRepository, ObjectMapper objectMapper) {
        this.tenantAlarmRuleConfigRepository = tenantAlarmRuleConfigRepository;
        this.objectMapper = objectMapper;
    }

    public <R> List<R> getRulesConfig(UUID tenantId, DeviceType deviceType, RuleType ruleType,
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

    public String ruleName(JsonNode rule) {
        String name = rule.path("name").asString();
        if (name != null && !name.isBlank()) {
            return name;
        }
        return rule.path("ruleName").asString();
    }

    public String ruleId(JsonNode rule) {
        String id = rule.path("RuleId").asString();
        if (id != null && !id.isBlank()) {
            return id;
        }
        return rule.path("ruleId").asString();
    }

    public JsonNode getRulesArray(UUID tenantId) {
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

    private TenantAlarmRuleConfig getConfig(UUID tenantId) {
        TenantAlarmRuleConfig config = tenantAlarmRuleConfigRepository.findById(tenantId).orElse(null);
        if (config == null || config.getRuleConfig() == null) {
            log.warn("No rule configuration for tenant {}", tenantId);
            return null;
        }
        return config;
    }
}
