package com.bachelorprojekt_backend.service.rule_evaluator;

import com.bachelorprojekt_backend.alarm.LowSignalStrengthAlarm;
import com.bachelorprojekt_backend.model.AlarmConfig;
import com.bachelorprojekt_backend.model.CurrentStatusReading;
import com.bachelorprojekt_backend.model.Device;
import com.bachelorprojekt_backend.model.DeviceEvent;
import com.bachelorprojekt_backend.model.StatusReading;
import com.bachelorprojekt_backend.model.StatusReadingState;
import com.bachelorprojekt_backend.repository.CurrentStatusReadingRepository;
import com.bachelorprojekt_backend.repository.StatusReadingRepository;
import com.bachelorprojekt_backend.rule.LowSignalStrengthRule;
import com.bachelorprojekt_backend.service.AlarmConfigService;
import com.bachelorprojekt_backend.service.AlarmService;
import com.bachelorprojekt_backend.service.RuleConfigService;
import com.bachelorprojekt_backend.types.DeviceType;
import com.bachelorprojekt_backend.types.RuleType;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Component
public class LowSignalStrengthEvaluator {
    private final RuleConfigService ruleConfigService;
    private final AlarmConfigService alarmConfigService;
    private final AlarmService alarmService;
    private final StatusReadingRepository statusReadingRepository;
    private final CurrentStatusReadingRepository currentStatusReadingRepository;

    public LowSignalStrengthEvaluator(RuleConfigService ruleConfigService, AlarmConfigService alarmConfigService,
                                      AlarmService alarmService, StatusReadingRepository statusReadingRepository,
                                      CurrentStatusReadingRepository currentStatusReadingRepository) {
        this.ruleConfigService = ruleConfigService;
        this.alarmConfigService = alarmConfigService;
        this.alarmService = alarmService;
        this.statusReadingRepository = statusReadingRepository;
        this.currentStatusReadingRepository = currentStatusReadingRepository;
    }

    public void evaluate(DeviceEvent event, StatusReadingState currentState) {
        Integer signalStrength = currentState.getSignalStrength();
        if (signalStrength == null) {
            return;
        }

        Device device = event.getDevice();
        UUID tenantId = device.getDoor().getTenant().getId();
        for (LowSignalStrengthRule rule : getRulesConfig(tenantId, device.getDeviceType())) {
            if (isLowSignalSustained(event, signalStrength, rule)) {
                for (AlarmConfig alarmConfig : alarmConfigService.getAlarmsConfig(tenantId)) {
                    if (alarmConfig.getRuleId().equals(rule.ruleId())) {
                        LowSignalStrengthAlarm alarm = new LowSignalStrengthAlarm(
                                RuleType.LOW_SIGNAL_STRENGTH, tenantId, device.getId(),
                                device.getDoor().getId(), event.getId(), rule.ruleId(), rule.name(),
                                alarmConfig.getSeverity(), event.getOccurredAt(), signalStrength,
                                rule.signalStrengthThreshold(), rule.durationMinutes());
                        var savedAlarm = alarmService.saveAlarm(event, alarm);
                        log.info("Rule type of alarm to be saved: {}", savedAlarm.getType()); // Log for testing purposes
                        alarmService.send(alarm);
                        alarmService.publishNotificationRequested(savedAlarm.getId(), alarm);
                    }
                }
            }
        }
    }

    private boolean isLowSignalSustained(DeviceEvent event, Integer signalStrength, LowSignalStrengthRule rule) {
        if (signalStrength > rule.signalStrengthThreshold()) {
            return false;
        }

        Instant occurredAt = event.getOccurredAt();
        Instant start = occurredAt.minus(rule.durationMinutes(), ChronoUnit.MINUTES);
        UUID deviceId = event.getDevice().getId();

        Integer signalAtWindowStart = signalAtOrBefore(event.getDevice(), deviceId, start);
        if (signalAtWindowStart == null || signalAtWindowStart > rule.signalStrengthThreshold()) {
            return false;
        }

        if (statusReadingRepository.existsByDevice_IdAndReadAtAfterAndReadAtLessThanEqualAndState_SignalStrengthGreaterThan(
                deviceId, start, occurredAt, rule.signalStrengthThreshold())) {
            return false;
        }

        CurrentStatusReading previousCurrent = currentStatusReadingRepository.findByDevice(event.getDevice());
        if (previousCurrent == null || previousCurrent.getReadAt() == null || previousCurrent.getState() == null) {
            return true;
        }
        Integer previousSignal = previousCurrent.getState().getSignalStrength();
        return previousSignal == null
                || previousCurrent.getReadAt().isAfter(occurredAt)
                || !previousCurrent.getReadAt().isAfter(start)
                || previousSignal <= rule.signalStrengthThreshold();
    }

    private Integer signalAtOrBefore(Device device, UUID deviceId, Instant readAt) {
        Optional<StatusReading> lastHistory = statusReadingRepository
                .findTopByDevice_IdAndReadAtLessThanEqualOrderByReadAtDesc(deviceId, readAt);
        Integer signalFromHistory = lastHistory
                .map(StatusReading::getState)
                .map(StatusReadingState::getSignalStrength)
                .orElse(null);

        CurrentStatusReading previousCurrent = currentStatusReadingRepository.findByDevice(device);
        if (previousCurrent == null || previousCurrent.getReadAt() == null || previousCurrent.getState() == null) {
            return signalFromHistory;
        }
        if (previousCurrent.getReadAt().isAfter(readAt)) {
            return signalFromHistory;
        }
        Integer signalFromCurrent = previousCurrent.getState().getSignalStrength();
        if (signalFromCurrent == null) {
            return signalFromHistory;
        }
        if (signalFromHistory == null) {
            return signalFromCurrent;
        }
        Instant historyReadAt = lastHistory.map(StatusReading::getReadAt).orElse(null);
        return historyReadAt == null || previousCurrent.getReadAt().isAfter(historyReadAt)
                ? signalFromCurrent
                : signalFromHistory;
    }

    public List<LowSignalStrengthRule> getRulesConfig(UUID tenantId, DeviceType deviceType) {
        return ruleConfigService.getRulesConfig(tenantId, deviceType, RuleType.LOW_SIGNAL_STRENGTH, this::toLowSignalStrengthRule);
    }

    private Optional<LowSignalStrengthRule> toLowSignalStrengthRule(JsonNode rule) {
        String ruleId = ruleConfigService.ruleId(rule);
        if (ruleId == null || ruleId.isBlank()) {
            log.warn("Invalid low signal strength rule: RuleId must be set");
            return Optional.empty();
        }
        JsonNode condition = rule.path("ruleCondition");
        if (positiveInt(condition.get("signalStrengthThreshold")) || positiveInt(condition.get("durationMinutes"))) {
            log.warn("Invalid low signal strength rule: signalStrengthThreshold and durationMinutes must be positive integers");
            return Optional.empty();
        }
        return Optional.of(new LowSignalStrengthRule(
                ruleId,
                ruleConfigService.ruleName(rule),
                condition.get("signalStrengthThreshold").intValue(),
                condition.get("durationMinutes").intValue()
        ));
    }

    private boolean positiveInt(JsonNode value) {
        return value == null || !value.isIntegralNumber() || !value.canConvertToInt() || value.intValue() <= 0;
    }
}
