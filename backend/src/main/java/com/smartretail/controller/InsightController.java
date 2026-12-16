package com.smartretail.controller;

import com.smartretail.dto.InsightDTO;
import com.smartretail.service.InsightService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/insights")
public class InsightController {

    private final InsightService insightService;

    public InsightController(InsightService insightService) {
        this.insightService = insightService;
    }

    @GetMapping
    public List<InsightDTO> getInsights(@RequestAttribute("userId") Integer userId) {
        return insightService.getInsights(userId);
    }
}
