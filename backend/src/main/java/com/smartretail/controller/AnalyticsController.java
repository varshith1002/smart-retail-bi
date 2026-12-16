package com.smartretail.controller;

import com.smartretail.dto.AnalyticsDTO;
import com.smartretail.service.AnalyticsService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/analytics")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    public AnalyticsController(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @GetMapping
    public AnalyticsDTO getAnalytics(@RequestAttribute("userId") Integer userId) {
        return analyticsService.getAnalytics(userId);
    }
}
