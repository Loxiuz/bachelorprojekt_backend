package com.bachelorprojekt_backend.service;

import com.bachelorprojekt_backend.notification.EmailNotificationMessage;
import com.bachelorprojekt_backend.types.RuleType;
import com.bachelorprojekt_backend.types.Severity;
import org.junit.jupiter.api.Test;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.ArgumentCaptor.forClass;

class NotificationEmailServiceTest {
    private final JavaMailSender mailSender = mock(JavaMailSender.class);
    private final NotificationEmailService notificationEmailService =
            new NotificationEmailService(mailSender, "no-reply@alarm.local");

    @Test
    void sendsOneEmailPerRecipient() {
        EmailNotificationMessage message = new EmailNotificationMessage(
                UUID.randomUUID(),
                UUID.randomUUID(),
                UUID.randomUUID(),
                "low_battery_1",
                "Low battery",
                RuleType.LOW_BATTERY,
                Severity.MEDIUM,
                Instant.parse("2026-01-01T12:00:00Z"),
                UUID.randomUUID(),
                UUID.randomUUID(),
                List.of("first@example.com", "second@example.com")
        );

        notificationEmailService.send(message);

        var mailCaptor = forClass(SimpleMailMessage.class);
        verify(mailSender, times(2)).send(mailCaptor.capture());
        assertEquals("first@example.com", mailCaptor.getAllValues().get(0).getTo()[0]);
        assertEquals("second@example.com", mailCaptor.getAllValues().get(1).getTo()[0]);
        assertEquals("no-reply@alarm.local", mailCaptor.getAllValues().get(0).getFrom());
        assertTrue(mailCaptor.getAllValues().get(0).getSubject().contains("Low battery"));
    }
}
