package com.bachelorprojekt_backend.controller;

import com.bachelorprojekt_backend.dto.ActivityListItemResponse;
import com.bachelorprojekt_backend.service.ActivityService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/activities")
public class ActivityController {
    private final ActivityService activityService;

    public ActivityController(ActivityService activityService) {
        this.activityService = activityService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'TENANT_USER', 'TENANT_ADMIN')")
    public ResponseEntity<List<ActivityListItemResponse>> getActivities(
            @RequestParam(required = false, defaultValue = "all") String tab,
            @RequestParam(required = false) String q,
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "50") int size
    ) {
        return ResponseEntity.ok(activityService.getActivities(tab, q, page, size));
    }
}

