package com.bachelorprojekt_backend.controller;

import com.bachelorprojekt_backend.dto.DeviceEventListItemResponse;
import com.bachelorprojekt_backend.service.DeviceEventService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/events")
public class DeviceEventController {
    private final DeviceEventService deviceEventService;

    public DeviceEventController(DeviceEventService deviceEventService) {
        this.deviceEventService = deviceEventService;
    }

    @GetMapping("/all")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public List<DeviceEventListItemResponse> getEvents() {
        return deviceEventService.getEvents();
    }
}
