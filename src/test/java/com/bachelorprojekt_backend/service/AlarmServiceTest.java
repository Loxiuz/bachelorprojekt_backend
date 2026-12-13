package com.bachelorprojekt_backend.service;

import com.bachelorprojekt_backend.exception_handler.NotFoundException;
import com.bachelorprojekt_backend.model.Alarm;
import com.bachelorprojekt_backend.model.Device;
import com.bachelorprojekt_backend.model.DeviceEvent;
import com.bachelorprojekt_backend.repository.AlarmRepository;
import com.bachelorprojekt_backend.types.RuleType;
import com.bachelorprojekt_backend.types.Severity;
import org.jspecify.annotations.NonNull;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.springframework.transaction.support.AbstractPlatformTransactionManager;
import org.springframework.transaction.support.DefaultTransactionStatus;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.any;

@ExtendWith(MockitoExtension.class)
class AlarmServiceTest {
    @Mock ApplicationEventPublisher events;
    @Mock AlarmRepository alarmRepository;
    @Mock TenantAccessService tenantAccessService;
    @InjectMocks AlarmService alarmService;

    private Alarm createAlarm(){
        Device device = new Device();
        device.setId(UUID.randomUUID());
        DeviceEvent event = new DeviceEvent();
        event.setId(UUID.randomUUID());
        Alarm alarm = new Alarm();
        alarm.setId(UUID.randomUUID());
        alarm.setDeviceEvent(event);
        alarm.setDevice(device);
        alarm.setAcknowledged(false);
        alarm.setCreatedAt(Instant.now());
        alarm.setType(RuleType.HIGH_ACTIVITY);
        alarm.setSeverity(Severity.HIGH);
        return alarm;
    }

    @Test
    void acknowledgeIsSetForAlarm() {
        Alarm alarm = createAlarm();
        UUID tenantId = UUID.randomUUID();

        when(tenantAccessService.getCurrentTenantId()).thenReturn(tenantId);
        when(alarmRepository.findByIdAndDevice_Door_Tenant_Id(alarm.getId(), tenantId)).thenReturn(Optional.of(alarm));

        alarmService.acknowledgeAlarm(alarm.getId());

        assertTrue(alarm.isAcknowledged());
        verify(alarmRepository).save(alarm);
    }

    @Test
    void acknowledgeMissingAlarmThrowsNotFound() {
        UUID alarmId = UUID.randomUUID();
        UUID tenantId = UUID.randomUUID();
        when(tenantAccessService.getCurrentTenantId()).thenReturn(tenantId);
        when(alarmRepository.findByIdAndDevice_Door_Tenant_Id(alarmId, tenantId)).thenReturn(Optional.empty());

        NotFoundException exception = assertThrows(NotFoundException.class,
                () -> alarmService.acknowledgeAlarm(alarmId));

        assertEquals("Alarm not found with id: " + alarmId, exception.getMessage());
        verify(alarmRepository, never()).save(any());
    }

    @Configuration
    @EnableTransactionManagement
    static class TestConfig {
        @Bean
        AlarmService alarmService(ApplicationEventPublisher events,
                                  AlarmRepository alarmRepository,
                                  TenantAccessService tenantAccessService) {
            return new AlarmService(events, alarmRepository, tenantAccessService);
        }

        @Bean
        AlarmRepository alarmRepository() {
            return mock(AlarmRepository.class);
        }

        @Bean
        TenantAccessService tenantAccessService() {
            return mock(TenantAccessService.class);
        }

        @Bean
        PlatformTransactionManager transactionManager() {
            return new AbstractPlatformTransactionManager() {
                @Override protected Object doGetTransaction() { return new Object(); }
                @Override protected void doBegin(@NonNull Object transaction, @NonNull TransactionDefinition definition) {
                    // no-op
                }
                @Override protected void doCommit(@NonNull DefaultTransactionStatus status) {
                    // no-op
                }
                @Override protected void doRollback(@NonNull DefaultTransactionStatus status) {
                    // no-op
                }
            };
        }
    }
}
