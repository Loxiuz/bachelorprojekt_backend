package com.bachelorprojekt_backend.service;

import com.bachelorprojekt_backend.dto.UpdateAlarmConfigNotificationTypeRequest;
import com.bachelorprojekt_backend.model.TenantAlarmRuleConfig;
import com.bachelorprojekt_backend.types.NotificationType;
import com.bachelorprojekt_backend.types.Severity;
import com.bachelorprojekt_backend.repository.TenantAlarmRuleConfigRepository;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AlarmConfigServiceTest {
    private final TenantAlarmRuleConfigRepository configs = mock(TenantAlarmRuleConfigRepository.class);
    private final TenantAccessService tenantAccessService = mock(TenantAccessService.class);
    private final JsonMapper objectMapper = JsonMapper.builder().build();
    private final AlarmConfigService service = new AlarmConfigService(configs, objectMapper, tenantAccessService);
    private final UUID tenantId = UUID.randomUUID();

    @Test
    void returnsAlarmsArrayForValidTenantConfig() {
        TenantAlarmRuleConfig config = new TenantAlarmRuleConfig();
        config.setAlarmConfig("""
                {"alarms":[{"ruleId":"high_activity_1"},{"ruleId":"low_battery_1"}]}
                """);
        when(configs.findById(tenantId)).thenReturn(Optional.of(config));

        assertEquals(2, service.getAlarmsArray(tenantId).size());
    }

    @Test
    void mapsAlarmConfigToDomainModel() {
        TenantAlarmRuleConfig config = new TenantAlarmRuleConfig();
        config.setAlarmConfig("""
                {"alarms":[
                  {"ruleId":"high_activity_1","severity":"MEDIUM","notificationTypes":["EMAIL"]},
                  {"ruleId":"low_battery_1","severity":"HIGH","notificationTypes":["EMAIL"]}
                ]}
                """);
        when(configs.findById(tenantId)).thenReturn(Optional.of(config));

        var alarms = service.getAlarmsConfig(tenantId);
        assertEquals(2, alarms.size());
        assertEquals("high_activity_1", alarms.get(0).getRuleId());
        assertEquals(Severity.MEDIUM, alarms.get(0).getSeverity());
        assertEquals(java.util.List.of(NotificationType.EMAIL), alarms.get(0).getNotificationTypes());
        assertEquals("low_battery_1", alarms.get(1).getRuleId());
        assertEquals(Severity.HIGH, alarms.get(1).getSeverity());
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

    @Test
    void addsNotificationTypeWhenMissing() {
        String ruleId = "ruleId";
        TenantAlarmRuleConfig config = new TenantAlarmRuleConfig();
        config.setAlarmConfig("""
                {"alarms":[{"ruleId":"%s","severity":"HIGH","notificationTypes":[]}]}
                """.formatted(ruleId));
        when(configs.findById(tenantId)).thenReturn(Optional.of(config));
        when(tenantAccessService.getCurrentTenantId()).thenReturn(tenantId);

        service.updateNotificationType(new UpdateAlarmConfigNotificationTypeRequest(ruleId, NotificationType.EMAIL));

        assertEquals(
                objectMapper.readTree("""
                        {"alarms":[{"ruleId":"%s","severity":"HIGH","notificationTypes":["EMAIL"]}]}
                        """.formatted(ruleId)),
                objectMapper.readTree(config.getAlarmConfig())
        );
        verify(configs).save(config);
    }

    @Test
    void removesNotificationTypeWhenPresent() {
        String ruleId = "ruleId";
        TenantAlarmRuleConfig config = new TenantAlarmRuleConfig();
        config.setAlarmConfig("""
                {"alarms":[{"ruleId":"%s","severity":"HIGH","notificationTypes":["EMAIL"]}]}
                """.formatted(ruleId));
        when(configs.findById(tenantId)).thenReturn(Optional.of(config));
        when(tenantAccessService.getCurrentTenantId()).thenReturn(tenantId);

        service.updateNotificationType(new UpdateAlarmConfigNotificationTypeRequest(ruleId, NotificationType.EMAIL));

        assertEquals(
                objectMapper.readTree("""
                        {"alarms":[{"ruleId":"%s","severity":"HIGH","notificationTypes":[]}]}
                        """.formatted(ruleId)),
                objectMapper.readTree(config.getAlarmConfig())
        );
        verify(configs).save(config);
    }

    @Test
    void createsNotificationTypesArrayWhenMissingAndAddsType() {
        String ruleId = "ruleId";
        TenantAlarmRuleConfig config = new TenantAlarmRuleConfig();
        config.setAlarmConfig("""
                {"alarms":[{"ruleId":"%s","severity":"HIGH"}]}
                """.formatted(ruleId));
        when(configs.findById(tenantId)).thenReturn(Optional.of(config));
        when(tenantAccessService.getCurrentTenantId()).thenReturn(tenantId);

        service.updateNotificationType(new UpdateAlarmConfigNotificationTypeRequest(ruleId, NotificationType.EMAIL));

        assertEquals(
                objectMapper.readTree("""
                        {"alarms":[{"ruleId":"%s","severity":"HIGH","notificationTypes":["EMAIL"]}]}
                        """.formatted(ruleId)),
                objectMapper.readTree(config.getAlarmConfig())
        );
        verify(configs).save(config);
    }

    @Test
    void throwsForInvalidUpdateRequest() {
        assertThrows(IllegalArgumentException.class, () -> service.updateNotificationType(null));
        assertThrows(IllegalArgumentException.class, () -> service.updateNotificationType(
                new UpdateAlarmConfigNotificationTypeRequest("", NotificationType.EMAIL)
        ));
        assertThrows(IllegalArgumentException.class, () -> service.updateNotificationType(
                new UpdateAlarmConfigNotificationTypeRequest("ruleId", null)
        ));
    }

    @Test
    void throwsWhenTenantConfigMissingForNotificationUpdate() {
        when(tenantAccessService.getCurrentTenantId()).thenReturn(tenantId);
        when(configs.findById(tenantId)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> service.updateNotificationType(
                new UpdateAlarmConfigNotificationTypeRequest("ruleId", NotificationType.EMAIL)
        ));
        verify(configs, never()).save(org.mockito.ArgumentMatchers.any(TenantAlarmRuleConfig.class));
    }

    @Test
    void throwsWhenAlarmConfigJsonInvalidForNotificationUpdate() {
        TenantAlarmRuleConfig config = new TenantAlarmRuleConfig();
        config.setAlarmConfig("{invalid");
        when(tenantAccessService.getCurrentTenantId()).thenReturn(tenantId);
        when(configs.findById(tenantId)).thenReturn(Optional.of(config));

        assertThrows(IllegalArgumentException.class, () -> service.updateNotificationType(
                new UpdateAlarmConfigNotificationTypeRequest("ruleId", NotificationType.EMAIL)
        ));
        verify(configs, never()).save(org.mockito.ArgumentMatchers.any(TenantAlarmRuleConfig.class));
    }

    @Test
    void throwsWhenTargetRuleNotFound() {
        TenantAlarmRuleConfig config = new TenantAlarmRuleConfig();
        config.setAlarmConfig("""
                {"alarms":[{"ruleId":"otherRule","severity":"HIGH","notificationTypes":[]}]}
                """);
        when(tenantAccessService.getCurrentTenantId()).thenReturn(tenantId);
        when(configs.findById(tenantId)).thenReturn(Optional.of(config));

        assertThrows(IllegalArgumentException.class, () -> service.updateNotificationType(
                new UpdateAlarmConfigNotificationTypeRequest("ruleId", NotificationType.EMAIL)
        ));
        verify(configs, never()).save(org.mockito.ArgumentMatchers.any(TenantAlarmRuleConfig.class));
    }

    @Test
    void throwsWhenNotificationTypesIsNotArray() {
        TenantAlarmRuleConfig config = new TenantAlarmRuleConfig();
        config.setAlarmConfig("""
                {"alarms":[{"ruleId":"ruleId","severity":"HIGH","notificationTypes":{"type":"EMAIL"}}]}
                """);
        when(tenantAccessService.getCurrentTenantId()).thenReturn(tenantId);
        when(configs.findById(tenantId)).thenReturn(Optional.of(config));

        assertThrows(IllegalArgumentException.class, () -> service.updateNotificationType(
                new UpdateAlarmConfigNotificationTypeRequest("ruleId", NotificationType.EMAIL)
        ));
        verify(configs, never()).save(org.mockito.ArgumentMatchers.any(TenantAlarmRuleConfig.class));
    }
}
