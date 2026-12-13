package com.bachelorprojekt_backend.dto;

import com.bachelorprojekt_backend.types.NotificationType;

public record UpdateAlarmConfigNotificationTypeRequest(String ruleId, NotificationType notificationType) {
}
