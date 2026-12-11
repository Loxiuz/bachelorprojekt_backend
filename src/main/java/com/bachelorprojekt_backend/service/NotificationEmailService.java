package com.bachelorprojekt_backend.service;

import com.bachelorprojekt_backend.notification.EmailNotificationMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@ConditionalOnProperty(name = "app.notifications.email.enabled", havingValue = "true", matchIfMissing = true)
public class NotificationEmailService {
    private final JavaMailSender javaMailSender;
    private final String senderAddress;

    public NotificationEmailService(JavaMailSender javaMailSender,
                                    @Value("${app.notifications.mail.from}") String senderAddress) {
        this.javaMailSender = javaMailSender;
        this.senderAddress = senderAddress;
    }

    public void send(EmailNotificationMessage message) {
        for (String recipient : message.recipients()) {
            SimpleMailMessage mailMessage = new SimpleMailMessage();
            mailMessage.setFrom(senderAddress);
            mailMessage.setTo(recipient);
            mailMessage.setSubject(buildSubject(message));
            mailMessage.setText(buildBody(message));
            javaMailSender.send(mailMessage);
        }
    }

    private String buildSubject(EmailNotificationMessage message) {
        return "Alarm triggered: %s (%s)".formatted(message.ruleName(), message.severity());
    }

    private String buildBody(EmailNotificationMessage message) {
        return """
                Alarm notification

                Alarm ID: %s
                Rule ID: %s
                Device Event ID: %s
                Rule name: %s
                Rule type: %s
                Severity: %s
                Tenant ID: %s
                Door ID: %s
                Device ID: %s
                Occurred at: %s
                """.formatted(
                message.alarmId(),
                message.ruleId(),
                message.deviceEventId(),
                message.ruleName(),
                message.ruleType(),
                message.severity(),
                message.tenantId(),
                message.doorId(),
                message.deviceId(),
                message.occurredAt()
        );
    }
}
