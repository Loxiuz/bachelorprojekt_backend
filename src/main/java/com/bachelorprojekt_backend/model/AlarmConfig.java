package com.bachelorprojekt_backend.model;

import com.bachelorprojekt_backend.types.NotificationType;
import com.bachelorprojekt_backend.types.Severity;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
public class AlarmConfig {
    private String ruleId;
    private Severity severity;
    private List<NotificationType> notificationTypes;
}
