package com.bachelorprojekt_backend.service;

import com.bachelorprojekt_backend.alarm.AlarmScenario;
import com.bachelorprojekt_backend.alarm.HighActivityAlarm;
import com.bachelorprojekt_backend.alarm.AlarmNotificationRequested;
import com.bachelorprojekt_backend.exception_handler.NotFoundException;
import com.bachelorprojekt_backend.model.Alarm;
import com.bachelorprojekt_backend.model.DeviceEvent;
import com.bachelorprojekt_backend.repository.AlarmRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.event.TransactionalEventListener;

import java.util.UUID;

@Slf4j
@Service
public class AlarmService {
    private final ApplicationEventPublisher events;
    private final AlarmRepository alarmRepository;
    private final TenantAccessService tenantAccessService;

    public AlarmService(ApplicationEventPublisher events, AlarmRepository alarmRepository,
                        TenantAccessService tenantAccessService) {
        this.events = events;
        this.alarmRepository = alarmRepository;
        this.tenantAccessService = tenantAccessService;
    }

    public <T> void send(T alarm) {
        events.publishEvent(alarm);
    }

    public void publishNotificationRequested(UUID alarmId, AlarmScenario alarmScenario) {
        events.publishEvent(new AlarmNotificationRequested(
                alarmId,
                alarmScenario.tenantId(),
                alarmScenario.deviceEventId(),
                alarmScenario.ruleId(),
                alarmScenario.ruleName(),
                alarmScenario.ruleType(),
                alarmScenario.alarmSeverity(),
                alarmScenario.occurredAt(),
                alarmScenario.deviceId(),
                alarmScenario.doorId()
        ));
    }

    @TransactionalEventListener
    public void logCommittedAlarm(AlarmScenario alarm) {
        log.warn("tenantId={} deviceId={} doorId={} ruleId={} rule={} occurredAt={}",
                alarm.tenantId(), alarm.deviceId(), alarm.doorId(), alarm.ruleId(), alarm.ruleName(),
                alarm.occurredAt());
    }

    public Alarm saveAlarm(DeviceEvent deviceEvent, AlarmScenario alarmScenario) {
        Alarm alarmEntity = new Alarm();
        alarmEntity.setId(UUID.randomUUID());
        alarmEntity.setDevice(deviceEvent.getDevice());
        alarmEntity.setDeviceEvent(deviceEvent);
        alarmEntity.setType(alarmScenario.ruleType());
        alarmEntity.setSeverity(alarmScenario.alarmSeverity());
        alarmEntity.setAcknowledged(false);

        return alarmRepository.save(alarmEntity);
    }

    public void acknowledgeAlarm(UUID alarmId) throws NotFoundException {
        UUID tenantId = tenantAccessService.getCurrentTenantId();
        Alarm alarm = alarmRepository.findByIdAndDevice_Door_Tenant_Id(alarmId, tenantId).orElse(null);
        if(alarm == null ) {
            throw new NotFoundException("Alarm not found with id: " + alarmId);
        }
        alarm.setAcknowledged(true);
        alarmRepository.save(alarm);
    }
}
