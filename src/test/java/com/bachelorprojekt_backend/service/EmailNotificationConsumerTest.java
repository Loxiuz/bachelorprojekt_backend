package com.bachelorprojekt_backend.service;

import com.bachelorprojekt_backend.notification.EmailNotificationMessage;
import com.bachelorprojekt_backend.types.RuleType;
import com.bachelorprojekt_backend.types.Severity;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class EmailNotificationConsumerTest {
    @Mock NotificationEmailService notificationEmailService;
    @InjectMocks EmailNotificationConsumer consumer;

    @Test
    void delegatesMessageToEmailService() {
        EmailNotificationMessage message = new EmailNotificationMessage(
                UUID.randomUUID(),
                UUID.randomUUID(),
                UUID.randomUUID(),
                "high_activity_1",
                "High activity",
                RuleType.HIGH_ACTIVITY,
                Severity.HIGH,
                Instant.parse("2026-01-01T12:00:00Z"),
                UUID.randomUUID(),
                UUID.randomUUID(),
                List.of("recipient@example.com")
        );

        consumer.consume(message);

        verify(notificationEmailService).send(message);
    }
}
