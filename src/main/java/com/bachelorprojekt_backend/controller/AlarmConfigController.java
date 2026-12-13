package com.bachelorprojekt_backend.controller;

import com.bachelorprojekt_backend.dto.UpdateAlarmConfigNotificationTypeRequest;
import com.bachelorprojekt_backend.service.AlarmConfigService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("alarm-configs")
public class AlarmConfigController {

    private final AlarmConfigService alarmConfigService;

    public AlarmConfigController(AlarmConfigService alarmConfigService) {
        this.alarmConfigService = alarmConfigService;
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'TENANT_ADMIN')")
    @PatchMapping("/notification-type")
    public void updateNotificationType(@RequestBody UpdateAlarmConfigNotificationTypeRequest request) {
        alarmConfigService.updateNotificationType(request);
    }
}
