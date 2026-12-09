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

class AlarmConfigServiceTest {
    private final TenantAlarmRuleConfigRepository configs = mock(TenantAlarmRuleConfigRepository.class);
    private final AlarmConfigService service = new AlarmConfigService(configs, JsonMapper.builder().build());
    private final UUID tenantId = UUID.randomUUID();

    @Test
    void returnsAlarmsArrayForValidTenantConfig() {
        TenantAlarmRuleConfig config = new TenantAlarmRuleConfig();
        config.setAlarmConfig("""
                {"alarms":[{"RuleId":"high_activity_1"},{"RuleId":"low_battery_1"}]}
                """);
        when(configs.findById(tenantId)).thenReturn(Optional.of(config));

        assertEquals(2, service.getAlarmsArray(tenantId).size());
    }

    @Test
    void returnsNullForMissingOrInvalidAlarmConfig() {
        when(configs.findById(tenantId)).thenReturn(Optional.empty());
        assertNull(service.getAlarmsArray(tenantId));

        TenantAlarmRuleConfig invalidJson = new TenantAlarmRuleConfig();
        invalidJson.setAlarmConfig("{invalid");
        when(configs.findById(tenantId)).thenReturn(Optional.of(invalidJson));
        assertNull(service.getAlarmsArray(tenantId));

        TenantAlarmRuleConfig invalidShape = new TenantAlarmRuleConfig();
        invalidShape.setAlarmConfig("{\"alarms\":{}}");
        when(configs.findById(tenantId)).thenReturn(Optional.of(invalidShape));
        assertNull(service.getAlarmsArray(tenantId));
    }
}
