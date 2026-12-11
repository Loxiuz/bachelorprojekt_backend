package com.bachelorprojekt_backend.service;

import com.bachelorprojekt_backend.alarm.AlarmNotificationRequested;
import com.bachelorprojekt_backend.config.RabbitMqConfig;
import com.bachelorprojekt_backend.model.AlarmConfig;
import com.bachelorprojekt_backend.model.User;
import com.bachelorprojekt_backend.notification.EmailNotificationMessage;
import com.bachelorprojekt_backend.repository.UserRepository;
import com.bachelorprojekt_backend.types.NotificationType;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@ConditionalOnProperty(name = "app.notifications.email.enabled", havingValue = "true", matchIfMissing = true)
public class NotificationRoutingService {
    private final AlarmConfigService alarmConfigService;
    private final UserRepository userRepository;
    private final RabbitTemplate rabbitTemplate;

    public NotificationRoutingService(AlarmConfigService alarmConfigService, UserRepository userRepository,
                                      RabbitTemplate rabbitTemplate) {
        this.alarmConfigService = alarmConfigService;
        this.userRepository = userRepository;
        this.rabbitTemplate = rabbitTemplate;
    }

    @TransactionalEventListener
    public void routeAlarmNotification(AlarmNotificationRequested notificationRequested) {
        Optional<AlarmConfig> alarmConfig = alarmConfigService.getAlarmsConfig(notificationRequested.tenantId()).stream()
                .filter(config -> notificationRequested.ruleId().equals(config.getRuleId()))
                .findFirst();
        if (alarmConfig.isEmpty()) {
            log.info("No alarm notification config found for tenantId={} ruleId={}", notificationRequested.tenantId(), notificationRequested.ruleId());
            return;
        }

        if (containsEmailNotificationType(alarmConfig.get())) {
            sendEmailNotification(notificationRequested);
        }

    }

    private void sendEmailNotification(AlarmNotificationRequested notificationRequested) {
        List<String> recipients = userRepository.findAllByTenant_Id(notificationRequested.tenantId()).stream()
                .map(User::getEmail)
                .filter(StringUtils::hasText)
                .distinct()
                .toList();

        if (recipients.isEmpty()) {
            log.warn("No email recipients configured for tenantId={} ruleId={}", notificationRequested.tenantId(), notificationRequested.ruleId());
            return;
        }

        EmailNotificationMessage message = new EmailNotificationMessage(
                notificationRequested.alarmId(),
                notificationRequested.tenantId(),
                notificationRequested.deviceEventId(),
                notificationRequested.ruleId(),
                notificationRequested.ruleName(),
                notificationRequested.ruleType(),
                notificationRequested.severity(),
                notificationRequested.occurredAt(),
                notificationRequested.deviceId(),
                notificationRequested.doorId(),
                recipients
        );
        rabbitTemplate.convertAndSend(RabbitMqConfig.NOTIFICATION_EXCHANGE, RabbitMqConfig.EMAIL_ROUTING_KEY, message);
    }

    private boolean containsEmailNotificationType(AlarmConfig alarmConfig) {
        for (String type : alarmConfig.getNotificationTypes()) {
            try {
                if (NotificationType.valueOf(type) == NotificationType.EMAIL) {
                    return true;
                }
            } catch (IllegalArgumentException ex) {
                log.warn("Unsupported notification type '{}' for ruleId={}", type, alarmConfig.getRuleId());
            }
        }
        return false;
    }
}
