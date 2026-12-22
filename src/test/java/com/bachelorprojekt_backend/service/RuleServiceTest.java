package com.bachelorprojekt_backend.service;

import com.bachelorprojekt_backend.alarm.HighActivityAlarm;
import com.bachelorprojekt_backend.alarm.LowBatteryAlarm;
import com.bachelorprojekt_backend.alarm.LowSignalStrengthAlarm;
import com.bachelorprojekt_backend.model.*;
import com.bachelorprojekt_backend.repository.CurrentStatusReadingRepository;
import com.bachelorprojekt_backend.repository.DeviceEventRepository;
import com.bachelorprojekt_backend.repository.StatusReadingRepository;
import com.bachelorprojekt_backend.repository.TenantAlarmRuleConfigRepository;
import com.bachelorprojekt_backend.rule.HighActivityRule;
import com.bachelorprojekt_backend.rule.LowBatteryRule;
import com.bachelorprojekt_backend.rule.LowSignalStrengthRule;
import com.bachelorprojekt_backend.service.rule_evaluator.HighActivityRuleEvaluator;
import com.bachelorprojekt_backend.service.rule_evaluator.LowBatteryRuleEvaluator;
import com.bachelorprojekt_backend.service.rule_evaluator.LowSignalStrengthEvaluator;
import com.bachelorprojekt_backend.types.RuleType;
import com.bachelorprojekt_backend.types.DeviceType;
import com.bachelorprojekt_backend.types.DeviceEventType;
import com.bachelorprojekt_backend.types.EntryPhoneStatus;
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
    private final StatusReadingRepository readings = mock(StatusReadingRepository.class);
    private final CurrentStatusReadingRepository currentReadings = mock(CurrentStatusReadingRepository.class);
    private final AlarmService alarmService = mock(AlarmService.class);
    private final ObjectMapper objectMapper = JsonMapper.builder().build();
    private final RuleConfigService ruleConfigs = new RuleConfigService(configs, objectMapper);
    private final TenantAccessService tenantAccessService = mock(TenantAccessService.class);
    private final AlarmConfigService alarmConfigs = new AlarmConfigService(configs, objectMapper, tenantAccessService);
    private final HighActivityRuleEvaluator highActivityEv = new HighActivityRuleEvaluator(openings, ruleConfigs, alarmConfigs, alarmService);
    private final LowBatteryRuleEvaluator lowBatteryEv = new LowBatteryRuleEvaluator(ruleConfigs, alarmConfigs, alarmService);
    private final LowSignalStrengthEvaluator lowSignalEv = new LowSignalStrengthEvaluator(
            ruleConfigs, alarmConfigs, alarmService, readings, currentReadings);
    private final RuleService rules = new RuleService(highActivityEv, lowBatteryEv, lowSignalEv);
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
        return device(tenant, DeviceType.DIGITAL_DOOR);
    }

    private Device device(UUID tenant, DeviceType type) {
        Tenant owner = new Tenant();
        owner.setId(tenant);
        Door door = new Door();
        door.setId(doorId);
        door.setTenant(owner);
        Device device = new Device();
        device.setId(deviceId);
        device.setDeviceType(type);
        device.setDoor(door);
        return device;
    }

    private DeviceEvent event(Device device, DeviceEventType type) {
        return event(device, type, now);
    }

    private DeviceEvent event(Device device, DeviceEventType type, Instant occurredAt) {
        DeviceEvent event = new DeviceEvent();
        event.setId(UUID.randomUUID());
        event.setDevice(device);
        event.setEventType(type);
        event.setOccurredAt(occurredAt);
        return event;
    }

    private StatusReading reading(Device device, Instant readAt, Integer signalStrength) {
        StatusReadingState state = new StatusReadingState();
        state.setSignalStrength(signalStrength);
        StatusReading reading = new StatusReading();
        reading.setId(UUID.randomUUID());
        reading.setDevice(device);
        reading.setReadAt(readAt);
        reading.setState(state);
        return reading;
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
    void lowSignalConfigUsesSameGenericFilteringAndValidationFlow() {
        config(tenantId, """
                {"rules":[
                  {"ruleId":"wrong_type","name":"Wrong type","ruleType":"LOW_BATTERY","deviceType":"ENTRY_PHONE",
                   "ruleCondition":{"minimumLevel":20}},
                  {"ruleId":"wrong_device","name":"Wrong device","ruleType":"LOW_SIGNAL_STRENGTH","deviceType":"DIGITAL_DOOR",
                   "ruleCondition":{"signalStrengthThreshold":25,"durationMinutes":10}},
                  {"ruleId":"invalid_threshold","name":"Invalid threshold","ruleType":"LOW_SIGNAL_STRENGTH","deviceType":"ENTRY_PHONE",
                   "ruleCondition":{"signalStrengthThreshold":0,"durationMinutes":10}},
                  {"ruleId":"invalid_duration","name":"Invalid duration","ruleType":"LOW_SIGNAL_STRENGTH","deviceType":"ENTRY_PHONE",
                   "ruleCondition":{"signalStrengthThreshold":25,"durationMinutes":0}},
                  {"ruleId":"valid_low_signal","name":"Valid low signal","ruleType":"LOW_SIGNAL_STRENGTH","deviceType":"ENTRY_PHONE",
                   "ruleCondition":{"signalStrengthThreshold":25,"durationMinutes":10}}
                ]}
                """);

        assertEquals(List.of(new LowSignalStrengthRule("valid_low_signal", "Valid low signal", 25, 10)),
                lowSignalEv.getRulesConfig(tenantId, DeviceType.ENTRY_PHONE));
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

    @Test
    void evaluateLowSignalStrengthRule() {
        config(tenantId, """
                {"rules":[
                  {"ruleId":"low_signal_1","name":"Low signal","ruleType":"LOW_SIGNAL_STRENGTH","deviceType":"ENTRY_PHONE",
                   "ruleCondition":{"signalStrengthThreshold":20,"durationMinutes":5}}
                ]}
                """, """
                {"alarms":[
                  {"ruleId":"low_signal_1","severity":"MEDIUM","notificationTypes":["EMAIL"]}
                ]}
                """);
        Device device = device(tenantId, DeviceType.ENTRY_PHONE);
        when(alarmService.saveAlarm(any(), any())).thenAnswer(invocation -> {
            var alarm = new Alarm();
            alarm.setId(UUID.randomUUID());
            return alarm;
        });
        CurrentStatusReading previousCurrent = new CurrentStatusReading();
        previousCurrent.setState(StatusReadingState.fromEntryPhone(64, true, 18, EntryPhoneStatus.IN_CALL));
        when(currentReadings.findByDevice(device)).thenReturn(previousCurrent);
        when(readings.existsByDevice_IdAndReadAtAfterAndReadAtLessThanEqualAndState_SignalStrengthGreaterThan(
                eq(deviceId), any(), any(), eq(20))).thenReturn(false);

        previousCurrent.setReadAt(now.minusSeconds(120));
        when(readings.findTopByDevice_IdAndReadAtLessThanEqualOrderByReadAtDesc(eq(deviceId), any()))
                .thenReturn(Optional.empty());
        rules.evaluateEventAndState(
                event(device, DeviceEventType.STATUS_CHANGED, now),
                StatusReadingState.fromEntryPhone(64, true, 21, EntryPhoneStatus.IN_CALL));
        verifyNoInteractions(alarmService);

        previousCurrent.setReadAt(now.minusSeconds(360));
        when(readings.findTopByDevice_IdAndReadAtLessThanEqualOrderByReadAtDesc(eq(deviceId), any()))
                .thenReturn(Optional.of(reading(device, now.minusSeconds(360), 19)));
        rules.evaluateEventAndState(
                event(device, DeviceEventType.STATUS_CHANGED, now.plusSeconds(240)),
                StatusReadingState.fromEntryPhone(64, true, 20, EntryPhoneStatus.IN_CALL));
        var captured = org.mockito.ArgumentCaptor.forClass(LowSignalStrengthAlarm.class);
        verify(alarmService).send(captured.capture());
        assertEquals(Severity.MEDIUM, captured.getValue().severity());
        assertEquals(20, captured.getValue().signalStrengthThreshold());
    }

    @Test
    void lowSignalStrengthDoesNotTriggerWhenWindowContainsStrongerSignal() {
        config(tenantId, """
                {"rules":[
                  {"ruleId":"low_signal_1","name":"Low signal","ruleType":"LOW_SIGNAL_STRENGTH","deviceType":"ENTRY_PHONE",
                   "ruleCondition":{"signalStrengthThreshold":20,"durationMinutes":5}}
                ]}
                """, """
                {"alarms":[
                  {"ruleId":"low_signal_1","severity":"MEDIUM","notificationTypes":["EMAIL"]}
                ]}
                """);
        Device device = device(tenantId, DeviceType.ENTRY_PHONE);
        CurrentStatusReading previousCurrent = new CurrentStatusReading();
        previousCurrent.setState(StatusReadingState.fromEntryPhone(64, true, 18, EntryPhoneStatus.IN_CALL));
        previousCurrent.setReadAt(now.minusSeconds(360));
        when(currentReadings.findByDevice(device)).thenReturn(previousCurrent);
        when(readings.findTopByDevice_IdAndReadAtLessThanEqualOrderByReadAtDesc(eq(deviceId), any()))
                .thenReturn(Optional.of(reading(device, now.minusSeconds(360), 19)));
        when(readings.existsByDevice_IdAndReadAtAfterAndReadAtLessThanEqualAndState_SignalStrengthGreaterThan(
                eq(deviceId), any(), any(), eq(20))).thenReturn(true);

        rules.evaluateEventAndState(
                event(device, DeviceEventType.STATUS_CHANGED, now.plusSeconds(240)),
                StatusReadingState.fromEntryPhone(64, true, 20, EntryPhoneStatus.IN_CALL));

        verify(alarmService, never()).send(any());
        verify(alarmService, never()).publishNotificationRequested(any(), any());
    }

    @Test
    void lowSignalStrengthTriggersWhenPreviousCurrentReadingIsMissing() {
        config(tenantId, """
                {"rules":[
                  {"ruleId":"low_signal_1","name":"Low signal","ruleType":"LOW_SIGNAL_STRENGTH","deviceType":"ENTRY_PHONE",
                   "ruleCondition":{"signalStrengthThreshold":20,"durationMinutes":5}}
                ]}
                """, """
                {"alarms":[
                  {"ruleId":"low_signal_1","severity":"MEDIUM","notificationTypes":["EMAIL"]}
                ]}
                """);
        Device device = device(tenantId, DeviceType.ENTRY_PHONE);
        when(alarmService.saveAlarm(any(), any())).thenAnswer(invocation -> {
            var alarm = new Alarm();
            alarm.setId(UUID.randomUUID());
            return alarm;
        });
        when(currentReadings.findByDevice(device)).thenReturn(null);
        when(readings.findTopByDevice_IdAndReadAtLessThanEqualOrderByReadAtDesc(eq(deviceId), any()))
                .thenReturn(Optional.of(reading(device, now.minusSeconds(360), 19)));
        when(readings.existsByDevice_IdAndReadAtAfterAndReadAtLessThanEqualAndState_SignalStrengthGreaterThan(
                eq(deviceId), any(), any(), eq(20))).thenReturn(false);

        rules.evaluateEventAndState(
                event(device, DeviceEventType.STATUS_CHANGED, now.plusSeconds(240)),
                StatusReadingState.fromEntryPhone(64, true, 20, EntryPhoneStatus.IN_CALL));

        verify(alarmService).send(any(LowSignalStrengthAlarm.class));
        verify(alarmService).publishNotificationRequested(any(UUID.class), any());
    }
}
