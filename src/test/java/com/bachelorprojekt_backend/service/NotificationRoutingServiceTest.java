package com.bachelorprojekt_backend.service;

import com.bachelorprojekt_backend.alarm.AlarmNotificationRequested;
import com.bachelorprojekt_backend.config.RabbitMqConfig;
import com.bachelorprojekt_backend.model.AlarmConfig;
import com.bachelorprojekt_backend.model.User;
import com.bachelorprojekt_backend.notification.EmailNotificationMessage;
import com.bachelorprojekt_backend.repository.UserRepository;
import com.bachelorprojekt_backend.types.RuleType;
import com.bachelorprojekt_backend.types.Severity;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NotificationRoutingServiceTest {
    @Mock AlarmConfigService alarmConfigService;
    @Mock UserRepository userRepository;
    @Mock RabbitTemplate rabbitTemplate;
    @InjectMocks NotificationRoutingService notificationRoutingService;

    @Test
    void publishesEmailMessageForConfiguredRuleWithTenantRecipients() {
        UUID alarmId = UUID.randomUUID();
        UUID tenantId = UUID.randomUUID();
        UUID deviceEventId = UUID.randomUUID();
        AlarmNotificationRequested event = new AlarmNotificationRequested(
                alarmId,
                tenantId,
                deviceEventId,
                "low_battery_1",
                "Low battery",
                RuleType.LOW_BATTERY,
                Severity.MEDIUM,
                Instant.parse("2026-01-01T12:00:00Z"),
                UUID.randomUUID(),
                UUID.randomUUID()
        );
        when(alarmConfigService.getAlarmsConfig(tenantId)).thenReturn(List.of(
                new AlarmConfig("low_battery_1", Severity.MEDIUM, List.of("EMAIL"))
        ));
        when(userRepository.findAllByTenant_Id(tenantId)).thenReturn(List.of(
                user("tenant1@example.com"),
                user("tenant1@example.com"),
                user(""),
                user("tenant2@example.com")
        ));

        notificationRoutingService.routeAlarmNotification(event);

        ArgumentCaptor<EmailNotificationMessage> messageCaptor = ArgumentCaptor.forClass(EmailNotificationMessage.class);
        verify(rabbitTemplate).convertAndSend(
                eq(RabbitMqConfig.NOTIFICATION_EXCHANGE),
                eq(RabbitMqConfig.EMAIL_ROUTING_KEY),
                messageCaptor.capture()
        );
        assertEquals(alarmId, messageCaptor.getValue().alarmId());
        assertEquals(List.of("tenant1@example.com", "tenant2@example.com"), messageCaptor.getValue().recipients());
    }

    @Test
    void doesNotPublishWhenEmailNotificationTypeIsNotConfigured() {
        UUID alarmId = UUID.randomUUID();
        UUID tenantId = UUID.randomUUID();
        AlarmNotificationRequested event = new AlarmNotificationRequested(
                alarmId,
                tenantId,
                UUID.randomUUID(),
                "low_battery_1",
                "Low battery",
                RuleType.LOW_BATTERY,
                Severity.MEDIUM,
                Instant.parse("2026-01-01T12:00:00Z"),
                UUID.randomUUID(),
                UUID.randomUUID()
        );
        when(alarmConfigService.getAlarmsConfig(tenantId)).thenReturn(List.of(
                new AlarmConfig("low_battery_1", Severity.MEDIUM, List.of("PUSH"))
        ));

        notificationRoutingService.routeAlarmNotification(event);

        verifyNoInteractions(userRepository, rabbitTemplate);
    }

    private User user(String email) {
        User user = new User();
        user.setEmail(email);
        return user;
    }
}
