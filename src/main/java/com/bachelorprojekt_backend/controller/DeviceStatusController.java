package com.bachelorprojekt_backend.controller;

import com.bachelorprojekt_backend.dto.CurrentStatusResponse;
import com.bachelorprojekt_backend.dto.DeviceStatusDTO;
import com.bachelorprojekt_backend.service.DeviceStatusService;
import com.bachelorprojekt_backend.security.DevicePrincipal;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/statuses")
public class DeviceStatusController {
    private final DeviceStatusService deviceStatusService;

    public DeviceStatusController(DeviceStatusService deviceStatusService) {
        this.deviceStatusService = deviceStatusService;
    }

    @PostMapping("/new")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void saveDeviceStatus(@Valid @RequestBody DeviceStatusDTO status, Authentication authentication) {
        DevicePrincipal device = (DevicePrincipal) authentication.getPrincipal();
        assert device != null;
        deviceStatusService.saveDeviceStatus(status, device.id());
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'TENANT_ADMIN', 'TENANT_USER')")
    @GetMapping("/all/current")
    public List<CurrentStatusResponse> getAllCurrentStatuses() {
        return deviceStatusService.getAllCurrentStatusesByDoor();
    }
}
