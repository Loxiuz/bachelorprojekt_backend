package com.bachelorprojekt_backend.service;

import com.bachelorprojekt_backend.config.RabbitMqConfig;
import com.bachelorprojekt_backend.notification.EmailNotificationMessage;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

@Service
@ConditionalOnProperty(name = "app.notifications.email.enabled", havingValue = "true", matchIfMissing = true)
public class EmailNotificationConsumer {
    private final NotificationEmailService notificationEmailService;

    public EmailNotificationConsumer(NotificationEmailService notificationEmailService) {
        this.notificationEmailService = notificationEmailService;
    }

    @RabbitListener(queues = RabbitMqConfig.EMAIL_QUEUE)
    public void consume(EmailNotificationMessage message) {
        notificationEmailService.send(message);
    }
}
