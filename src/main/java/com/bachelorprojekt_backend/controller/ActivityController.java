package com.bachelorprojekt_backend.controller;

import com.bachelorprojekt_backend.dto.ActivityListItemResponse;
import com.bachelorprojekt_backend.service.ActivityFeedService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/activities")
public class ActivityController {
    private final ActivityFeedService activityFeedService;

    public ActivityController(ActivityFeedService activityFeedService) {
        this.activityFeedService = activityFeedService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public List<ActivityListItemResponse> getActivities(
            @RequestParam(required = false, defaultValue = "all") String tab,
            @RequestParam(required = false) String q
    ) {
        return activityFeedService.getActivities(tab, q);
    }
}

