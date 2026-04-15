package com.urbanissue.tracker.controller;
 
import com.urbanissue.tracker.dto.response.ApiResponse;

import com.urbanissue.tracker.service.impl.AnalyticsServiceImpl;

import org.springframework.http.ResponseEntity;

import org.springframework.security.access.prepost.PreAuthorize;

import org.springframework.web.bind.annotation.*;

import java.util.Map;
 
@RestController

@RequestMapping("/api/analytics")

@PreAuthorize("hasAnyRole('MUNICIPALITY','ADMIN')")

public class AnalyticsController {
 
    private final AnalyticsServiceImpl analyticsService;
 
    public AnalyticsController(AnalyticsServiceImpl analyticsService) {

        this.analyticsService = analyticsService;

    }
 
    @GetMapping("/summary")

    public ResponseEntity<ApiResponse<Map<String, Long>>> summary() {

        return ResponseEntity.ok(ApiResponse.success("Status summary", analyticsService.getStatusSummary()));

    }
 
    @GetMapping("/by-category")

    public ResponseEntity<ApiResponse<Map<String, Long>>> byCategory() {

        return ResponseEntity.ok(ApiResponse.success("Category summary", analyticsService.getCategorySummary()));

    }
 
    @GetMapping("/by-ward")

    @PreAuthorize("hasRole('ADMIN')")

    public ResponseEntity<ApiResponse<Map<String, Long>>> byWard() {

        return ResponseEntity.ok(ApiResponse.success("Ward summary", analyticsService.getWardSummary()));

    }
 
    @GetMapping("/monthly-trend")

    public ResponseEntity<ApiResponse<Map<String, Long>>> monthlyTrend(

            @RequestParam(defaultValue = "2026") int year) {

        return ResponseEntity.ok(ApiResponse.success("Monthly trend", analyticsService.getMonthlyTrend(year)));

    }

}
 