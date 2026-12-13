package com.bachelorprojekt_backend.controller;

import com.bachelorprojekt_backend.service.AlarmService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/alarms")
public class AlarmController {

    private final AlarmService alarmService;

    public AlarmController(AlarmService alarmService) {
        this.alarmService = alarmService;
    }

    @PostMapping("/{alarmId}/acknowledge")
    @PreAuthorize("hasAnyRole('ADMIN', 'TENANT_USER', 'TENANT_ADMIN')")
    public void acknowledgeAlarm(@PathVariable UUID alarmId) {

        alarmService.acknowledgeAlarm(alarmId);
    }
}
