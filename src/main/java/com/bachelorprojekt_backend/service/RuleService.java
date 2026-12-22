package com.bachelorprojekt_backend.service;

import com.bachelorprojekt_backend.model.Device;
import com.bachelorprojekt_backend.model.DeviceEvent;
import com.bachelorprojekt_backend.model.StatusReadingState;
import com.bachelorprojekt_backend.service.rule_evaluator.HighActivityRuleEvaluator;
import com.bachelorprojekt_backend.service.rule_evaluator.LowBatteryRuleEvaluator;
import com.bachelorprojekt_backend.service.rule_evaluator.LowSignalStrengthEvaluator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class RuleService {
    private final HighActivityRuleEvaluator highActivityRuleEvaluator;
    private final LowBatteryRuleEvaluator lowBatteryRuleEvaluator;
    private final LowSignalStrengthEvaluator lowSignalStrengthEvaluator;

    public RuleService(HighActivityRuleEvaluator highActivityRuleEvaluator, LowBatteryRuleEvaluator lowBatteryRuleEvaluator, LowSignalStrengthEvaluator lowSignalStrengthEvaluator) {
        this.highActivityRuleEvaluator = highActivityRuleEvaluator;
        this.lowBatteryRuleEvaluator = lowBatteryRuleEvaluator;
        this.lowSignalStrengthEvaluator = lowSignalStrengthEvaluator;
    }

    public void evaluateEventAndState(DeviceEvent event, StatusReadingState currentState) {
        Device device = event.getDevice();
        if (device.getDoor() == null || device.getDoor().getTenant() == null) {
            log.warn("Cannot evaluate high activity for device {}: tenant or door missing", device.getId());
            return;
        }

        evaluateHighActivityRule(event);
        evaluateLowBatteryRule(event, currentState);
        evaluateLowSignalStrengthRule(event, currentState);
//        evaluateDeviceErrorRule(event);
//        evaluateDoorOpenTooLongRule(event);
//        evaluateDeviceOfflineRule(event);
    }

    public void evaluateHighActivityRule(DeviceEvent event) {
        highActivityRuleEvaluator.evaluate(event);
    }

    public void evaluateLowBatteryRule(DeviceEvent event, StatusReadingState currentState) {
        lowBatteryRuleEvaluator.evaluate(event, currentState);
    }
    private void evaluateLowSignalStrengthRule(DeviceEvent event, StatusReadingState currentState) {
        lowSignalStrengthEvaluator.evaluate(event, currentState);
    }

//    public void evaluateDoorOpenTooLongRule(DeviceEvent event){
//        //TODO: Burde blive implementeret, men er ikke prioriteret
//    }
//
//    public void evaluateDeviceOfflineRule(DeviceEvent event) {
//        //TODO: Burde blive implementeret, men er ikke prioriteret
//    }
//
//    public void evaluateDeviceErrorRule(DeviceEvent event) {
//        //TODO: Burde blive implementeret, men er ikke prioriteret
//    }
}
