package com.bachelorprojekt_backend.service;

import com.bachelorprojekt_backend.alarm.HighActivityAlarm;
import com.bachelorprojekt_backend.alarm.LowBatteryAlarm;
import com.bachelorprojekt_backend.model.*;
import com.bachelorprojekt_backend.repository.DeviceEventRepository;
import com.bachelorprojekt_backend.repository.TenantAlarmRuleConfigRepository;
import com.bachelorprojekt_backend.rule.HighActivityRule;
import com.bachelorprojekt_backend.rule.LowBatteryRule;
import com.bachelorprojekt_backend.service.rule_evaluator.HighActivityRuleEvaluator;
import com.bachelorprojekt_backend.service.rule_evaluator.LowBatteryRuleEvaluator;
import com.bachelorprojekt_backend.types.RuleType;
import com.bachelorprojekt_backend.types.DeviceType;
import com.bachelorprojekt_backend.types.DeviceEventType;
import com.bachelorprojekt_backend.types.Severity;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RuleServiceTest {
    private static final String HIGH_ACTIVITY_ALARM_CONFIG = """
            {"alarms":[
              {"ruleId":"high_activity_1","severity":"HIGH","notificationTypes":["EMAIL"]}
            ]}
            """;
    private final TenantAlarmRuleConfigRepository configs = mock(TenantAlarmRuleConfigRepository.class);
    private final DeviceEventRepository openings = mock(DeviceEventRepository.class);
    private final AlarmService alarmService = mock(AlarmService.class);
    private final ObjectMapper objectMapper = JsonMapper.builder().build();
    private final RuleConfigService ruleConfigs = new RuleConfigService(configs, objectMapper);
    private final TenantAccessService tenantAccessService = mock(TenantAccessService.class);
    private final AlarmConfigService alarmConfigs = new AlarmConfigService(configs, objectMapper, tenantAccessService);
    private final HighActivityRuleEvaluator highActivityEv = new HighActivityRuleEvaluator(openings, ruleConfigs, alarmConfigs, alarmService);
    private final LowBatteryRuleEvaluator lowBatteryEv = new LowBatteryRuleEvaluator(ruleConfigs, alarmConfigs, alarmService);
    private final RuleService rules = new RuleService(highActivityEv, lowBatteryEv);
    private final UUID tenantId = UUID.randomUUID();
    private final UUID deviceId = UUID.randomUUID();
    private final UUID doorId = UUID.randomUUID();
    private final Instant now = Instant.parse("2026-01-01T12:00:00Z");
    private static final String CONFIG = """
            {"rules":[
              {"ruleId":"high_activity_1","name":"Høj aktivitet","ruleType":"HIGH_ACTIVITY","deviceType":"DIGITAL_DOOR",
               "ruleCondition":{"openings":5,"withinMinutes":10}}
            ]}
            """;
    private void config(UUID id, String ruleConfig) {
        TenantAlarmRuleConfig config = new TenantAlarmRuleConfig();
        config.setRuleConfig(ruleConfig);
        config.setAlarmConfig("{\"alarms\":[]}");
        when(configs.findById(id)).thenReturn(Optional.of(config));
    }

    private void config(UUID id, String ruleConfig, String alarmConfig) {
        TenantAlarmRuleConfig config = new TenantAlarmRuleConfig();
        config.setRuleConfig(ruleConfig);
        config.setAlarmConfig(alarmConfig);
        when(configs.findById(id)).thenReturn(Optional.of(config));
    }

    private Device device(UUID tenant) {
        Tenant owner = new Tenant();
        owner.setId(tenant);
        Door door = new Door();
        door.setId(doorId);
        door.setTenant(owner);
        Device device = new Device();
        device.setId(deviceId);
        device.setDeviceType(DeviceType.DIGITAL_DOOR);
        device.setDoor(door);
        return device;
    }

    private DeviceEvent event(Device device, DeviceEventType type) {
        DeviceEvent event = new DeviceEvent();
        event.setId(UUID.randomUUID());
        event.setDevice(device);
        event.setEventType(type);
        event.setOccurredAt(now);
        return event;
    }

    @Test
    void filtersRulesAndKeepsValidOnesWhenOthersAreInvalid() {
        config(tenantId, """
                {"rules":[
                  {"ruleId":"ignored","name":"Ignored","ruleType":"OTHER"},
                  {"ruleId":"other_device","name":"Other device","ruleType":"HIGH_ACTIVITY","deviceType":"OTHER",
                   "ruleCondition":{"openings":2,"withinMinutes":3}},
                  {"ruleId":"invalid_zero","name":"Invalid zero","ruleType":"HIGH_ACTIVITY","deviceType":"DIGITAL_DOOR",
                   "ruleCondition":{"openings":0,"withinMinutes":10}},
                  {"ruleId":"invalid_fractional","name":"Invalid fractional","ruleType":"HIGH_ACTIVITY","deviceType":"DIGITAL_DOOR",
                   "ruleCondition":{"openings":2.5,"withinMinutes":10}},
                  {"ruleId":"valid","name":"Valid","ruleType":"HIGH_ACTIVITY","deviceType":"DIGITAL_DOOR",
                   "ruleCondition":{"openings":5,"withinMinutes":10}}
                ]}
                """);

        assertEquals(List.of(new HighActivityRule("valid", "Valid", 5, 10)),
                highActivityEv.getRulesConfig(tenantId, DeviceType.DIGITAL_DOOR));
    }

    @Test
    void lowBatteryConfigUsesSameGenericFilteringAndValidationFlow() {
        config(tenantId, """
                {"rules":[
                  {"ruleId":"wrong_type","name":"Wrong type","ruleType":"HIGH_ACTIVITY","deviceType":"DIGITAL_DOOR",
                   "ruleCondition":{"openings":5,"withinMinutes":10}},
                  {"ruleId":"wrong_device","name":"Wrong device","ruleType":"LOW_BATTERY","deviceType":"OTHER",
                   "ruleCondition":{"minimumLevel":20}},
                  {"ruleId":"invalid_threshold","name":"Invalid threshold","ruleType":"LOW_BATTERY","deviceType":"DIGITAL_DOOR",
                   "ruleCondition":{"minimumLevel":0}},
                  {"ruleId":"valid_low_battery","name":"Valid low battery","ruleType":"LOW_BATTERY","deviceType":"DIGITAL_DOOR",
                   "ruleCondition":{"minimumLevel":15}}
                ]}
                """);

        assertEquals(List.of(new LowBatteryRule("valid_low_battery", "Valid low battery", 15)),
                lowBatteryEv.getRulesConfig(tenantId, DeviceType.DIGITAL_DOOR));
    }

    @Test
    void invalidOrMissingConfigurationDoesNotTriggerAlarm() {
        Device device = device(tenantId);
        when(configs.findById(tenantId)).thenReturn(Optional.empty());
        rules.evaluateEventAndState(event(device, DeviceEventType.DOOR_OPENED), new StatusReadingState(50, true, false, true));
        config(tenantId, "{invalid");
        rules.evaluateEventAndState(event(device, DeviceEventType.DOOR_OPENED), new StatusReadingState(50, true, false, true));
        config(tenantId, "{\"rules\":{}}");
        rules.evaluateEventAndState(event(device, DeviceEventType.DOOR_OPENED), new StatusReadingState(50, true, false, true));
        verifyNoInteractions(openings, alarmService);
    }

    @Test
    void evaluatesTenantAndDeviceSpecificRollingWindowAndThreshold() {
        config(tenantId, CONFIG, HIGH_ACTIVITY_ALARM_CONFIG);
        Device device = device(tenantId);
        when(openings.countByDeviceIdAndEventTypeAndOccurredAtAfterAndOccurredAtLessThanEqual(
                deviceId, DeviceEventType.DOOR_OPENED, now.minusSeconds(600), now)).thenReturn(3L, 4L, 5L, 6L);
        when(alarmService.saveAlarm(any(), any())).thenAnswer(invocation -> {
            var alarm = new Alarm();
            alarm.setId(UUID.randomUUID());
            return alarm;
        });

        rules.evaluateEventAndState(event(device, DeviceEventType.DOOR_OPENED), new StatusReadingState(50, true, false, true));
        rules.evaluateEventAndState(event(device, DeviceEventType.DOOR_OPENED), new StatusReadingState(50, true, false, true));
        rules.evaluateEventAndState(event(device, DeviceEventType.DOOR_OPENED), new StatusReadingState(50, true, false, true));
        rules.evaluateEventAndState(event(device, DeviceEventType.DOOR_OPENED), new StatusReadingState(50, true, false, true));

        var captured = org.mockito.ArgumentCaptor.forClass(HighActivityAlarm.class);
        verify(alarmService).send(captured.capture());
        assertEquals(RuleType.HIGH_ACTIVITY, captured.getValue().type());
        assertEquals(tenantId, captured.getValue().tenantId());
        assertEquals(deviceId, captured.getValue().deviceId());
        assertEquals(doorId, captured.getValue().doorId());
        assertEquals("high_activity_1", captured.getValue().ruleId());
        assertEquals("Høj aktivitet", captured.getValue().ruleName());
        assertEquals(now, captured.getValue().occurredAt());
        assertEquals(Severity.HIGH, captured.getValue().severity());
        assertEquals(5, captured.getValue().openings());
        assertEquals(10, captured.getValue().withinMinutes());
        verify(alarmService).publishNotificationRequested(any(UUID.class), any());
        verify(configs, times(9)).findById(tenantId);
        verify(openings, times(4)).countByDeviceIdAndEventTypeAndOccurredAtAfterAndOccurredAtLessThanEqual(
                deviceId, DeviceEventType.DOOR_OPENED, now.minusSeconds(600), now);
    }

    @Test
    void tenantRulesAndDifferentThresholdsAreEvaluatedSeparately() {
        UUID otherTenant = UUID.randomUUID();
        config(tenantId, CONFIG, HIGH_ACTIVITY_ALARM_CONFIG);
        config(otherTenant, """
                {"rules":[
                  {"ruleId":"two","name":"Two","ruleType":"HIGH_ACTIVITY","deviceType":"DIGITAL_DOOR",
                   "ruleCondition":{"openings":2,"withinMinutes":3}},
                  {"ruleId":"three","name":"Three","ruleType":"HIGH_ACTIVITY","deviceType":"DIGITAL_DOOR",
                   "ruleCondition":{"openings":3,"withinMinutes":4}}
                ]}
                """, """
                {"alarms":[
                  {"ruleId":"two","severity":"HIGH","notificationTypes":["EMAIL"]},
                  {"ruleId":"three","severity":"HIGH","notificationTypes":["EMAIL"]}
                ]}
                """);
        when(openings.countByDeviceIdAndEventTypeAndOccurredAtAfterAndOccurredAtLessThanEqual(
                deviceId, DeviceEventType.DOOR_OPENED, now.minusSeconds(180), now))
                .thenReturn(2L);
        when(openings.countByDeviceIdAndEventTypeAndOccurredAtAfterAndOccurredAtLessThanEqual(
                deviceId, DeviceEventType.DOOR_OPENED, now.minusSeconds(240), now))
                .thenReturn(3L);
        when(alarmService.saveAlarm(any(), any())).thenAnswer(invocation -> {
            var alarm = new Alarm();
            alarm.setId(UUID.randomUUID());
            return alarm;
        });

        rules.evaluateEventAndState(event(device(otherTenant), DeviceEventType.DOOR_OPENED), new StatusReadingState(50, true, false, true));
        var captured = org.mockito.ArgumentCaptor.forClass(HighActivityAlarm.class);
        verify(alarmService, times(2)).send(captured.capture());
        assertEquals(List.of("two", "three"), captured.getAllValues().stream().map(HighActivityAlarm::ruleId).toList());
        assertEquals(List.of("Two", "Three"), captured.getAllValues().stream().map(HighActivityAlarm::ruleName).toList());
        assertTrue(captured.getAllValues().stream().allMatch(alarm -> otherTenant.equals(alarm.tenantId())));
        verify(alarmService, times(2)).publishNotificationRequested(any(UUID.class), any());
        verify(configs, never()).findById(tenantId);
    }

    @Test
    void missingTenantIsLoggedWithoutAlarm() {
        Device device = new Device();
        device.setId(deviceId);
        rules.evaluateEventAndState(event(device, DeviceEventType.DOOR_OPENED), new StatusReadingState(50, true, false, true));
        verifyNoInteractions(configs, openings, alarmService);
    }

    @Test
    void evaluateLowBatteryRule() {
        config(tenantId, """
                {"rules":[
                  {"ruleId":"low_battery_1","name":"Low battery","ruleType":"LOW_BATTERY","deviceType":"DIGITAL_DOOR",
                   "ruleCondition":{"minimumLevel":20}}
                ]}
                """, """
                {"alarms":[
                  {"ruleId":"low_battery_1","severity":"MEDIUM","notificationTypes":["EMAIL"]}
                ]}
                """);
        Device device = device(tenantId);
        when(alarmService.saveAlarm(any(), any())).thenAnswer(invocation -> {
            var alarm = new Alarm();
            alarm.setId(UUID.randomUUID());
            return alarm;
        });

        rules.evaluateEventAndState(event(device, DeviceEventType.LOCKED), new StatusReadingState(25, true, false, true));
        verifyNoInteractions(alarmService);

        rules.evaluateEventAndState(event(device, DeviceEventType.LOCKED), new StatusReadingState(20, true, false, true));
        var captured = org.mockito.ArgumentCaptor.forClass(LowBatteryAlarm.class);
        verify(alarmService).send(captured.capture());
        assertEquals(Severity.MEDIUM, captured.getValue().severity());
    }
}
