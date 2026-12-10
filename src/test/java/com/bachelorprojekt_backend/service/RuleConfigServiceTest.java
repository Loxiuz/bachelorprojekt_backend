package com.bachelorprojekt_backend.service;

import com.bachelorprojekt_backend.model.TenantAlarmRuleConfig;
import com.bachelorprojekt_backend.repository.TenantAlarmRuleConfigRepository;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class RuleConfigServiceTest {
    private final TenantAlarmRuleConfigRepository configs = mock(TenantAlarmRuleConfigRepository.class);
    private final RuleConfigService service = new RuleConfigService(configs, JsonMapper.builder().build());
    private final UUID tenantId = UUID.randomUUID();

    @Test
    void returnsRulesArrayForValidTenantConfig() {
        TenantAlarmRuleConfig config = new TenantAlarmRuleConfig();
        config.setRuleConfig("""
                {"rules":[{"ruleId":"high_activity_1","ruleType":"HIGH_ACTIVITY"},{"ruleId":"low_battery_1","ruleType":"LOW_BATTERY"}]}
                """);
        when(configs.findById(tenantId)).thenReturn(Optional.of(config));

        assertEquals(2, service.getRulesArray(tenantId).size());
    }

    @Test
    void returnsNullForMissingOrInvalidRuleConfig() {
        when(configs.findById(tenantId)).thenReturn(Optional.empty());
        assertNull(service.getRulesArray(tenantId));

        TenantAlarmRuleConfig invalidJson = new TenantAlarmRuleConfig();
        invalidJson.setRuleConfig("{invalid");
        when(configs.findById(tenantId)).thenReturn(Optional.of(invalidJson));
        assertNull(service.getRulesArray(tenantId));

        TenantAlarmRuleConfig invalidShape = new TenantAlarmRuleConfig();
        invalidShape.setRuleConfig("{\"rules\":{}}");
        when(configs.findById(tenantId)).thenReturn(Optional.of(invalidShape));
        assertNull(service.getRulesArray(tenantId));
    }
}
