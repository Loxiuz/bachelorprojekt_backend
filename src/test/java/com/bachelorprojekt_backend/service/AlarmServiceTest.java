package com.bachelorprojekt_backend.service;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import com.bachelorprojekt_backend.alarm.HighActivityAlarm;
import com.bachelorprojekt_backend.dto.AlarmResponse;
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
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.springframework.transaction.support.AbstractPlatformTransactionManager;
import org.springframework.transaction.support.DefaultTransactionStatus;
import org.springframework.transaction.support.TransactionTemplate;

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
    void logsOnlyAfterCommitNotRollback() {
        Logger logger = (Logger) LoggerFactory.getLogger(AlarmService.class);
        var appender = new ListAppender<ILoggingEvent>();
        appender.start();
        logger.addAppender(appender);
        try (var context = new AnnotationConfigApplicationContext(TestConfig.class)) {
            var service = context.getBean(AlarmService.class);
            var transactions = new TransactionTemplate(context.getBean(PlatformTransactionManager.class));
            var alarm = new HighActivityAlarm(RuleType.HIGH_ACTIVITY, UUID.randomUUID(), UUID.randomUUID(),
                                UUID.randomUUID(), UUID.randomUUID(), "High activity",
                    Severity.HIGH, Instant.parse("2026-01-01T12:00:00Z"), 5, 10);

            transactions.executeWithoutResult(status -> {
                service.send(alarm);
                assertTrue(appender.list.isEmpty());
                status.setRollbackOnly();
            });
            assertTrue(appender.list.isEmpty());

            transactions.executeWithoutResult(status -> {
                service.send(alarm);
                assertTrue(appender.list.isEmpty());
            });
            assertEquals(1, appender.list.size());
            assertEquals(Level.WARN, appender.list.getFirst().getLevel());
            assertTrue(appender.list.getFirst().getFormattedMessage().contains("HIGH_ACTIVITY"));
            assertTrue(appender.list.getFirst().getFormattedMessage().contains(alarm.tenantId().toString()));
        } finally {
            logger.detachAppender(appender);
            appender.stop();
        }
    }

    @Test
    void testToResponse() {
        Alarm alarm = createAlarm();

        AlarmResponse response = alarmService.toResponse(alarm);

        assertEquals(response.id(), alarm.getId());
        assertEquals(response.deviceEventId(), alarm.getDeviceEvent().getId());
    }

    @Test
    void testToResponseWithNoDeviceEvent(){
        Alarm alarm = createAlarm();
        alarm.setDeviceEvent(null);

        AlarmResponse response = alarmService.toResponse(alarm);

        assertEquals(alarm.getId(), response.id());
        assertEquals(null, response.deviceEventId());
    }

    @Test
    void acknowledgeIsSetForAlarm() {
        Alarm alarm = createAlarm();

        when(alarmRepository.findById(alarm.getId())).thenReturn(Optional.of(alarm));

        alarmService.acknowledgeAlarm(alarm.getId());

        assertTrue(alarm.isAcknowledged());
        verify(alarmRepository).save(alarm);
    }

    @Test
    void acknowledgeMissingAlarmThrowsNotFound() {
        UUID alarmId = UUID.randomUUID();
        when(alarmRepository.findById(alarmId)).thenReturn(Optional.empty());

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
                                  AlarmRepository alarmRepository) {
            return new AlarmService(events, alarmRepository);
        }

        @Bean
        AlarmRepository alarmRepository() {
            return mock(AlarmRepository.class);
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
