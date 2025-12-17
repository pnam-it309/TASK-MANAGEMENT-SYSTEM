package com.example.analyticsservice.controller;

import com.example.analyticsservice.service.AnalyticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Map;

@Tag(name = "System Analytics", description = "APIs for system-wide analytics and reporting")
@RestController
@RequestMapping("/api/analytics/system")
@RequiredArgsConstructor
public class SystemAnalyticsController extends BaseController {

    private final AnalyticsService analyticsService;

    @Operation(summary = "Get system analytics",
               description = "Retrieves system-wide analytics and statistics for the specified date range")
    @GetMapping
    public ResponseEntity<Map<String, Object>> getSystemAnalytics(
            @Parameter(description = "Start date in yyyy-MM-dd format") 
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @Parameter(description = "End date in yyyy-MM-dd format") 
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @Parameter(description = "Period: daily, weekly, or monthly") 
            @RequestParam(defaultValue = "weekly") String period) {
        
        LocalDate end = endDate != null ? endDate : LocalDate.now();
        LocalDate start = startDate != null ? startDate : end.minusMonths(1);
        
        Map<String, Object> analytics = analyticsService.getSystemAnalytics(start, end, period);
        return ResponseEntity.ok(analytics);
    }

    @Operation(summary = "Trigger data collection",
               description = "Manually triggers the data collection and processing job")
    @PostMapping("/collect")
    public ResponseEntity<String> triggerDataCollection() {
        analyticsService.collectAndProcessData();
        return ResponseEntity.ok("Data collection and processing started");
    }

    @Operation(summary = "Cleanup old analytics data",
               description = "Removes analytics data older than the specified number of days")
    @DeleteMapping("/cleanup")
    public ResponseEntity<String> cleanupOldAnalytics(
            @Parameter(description = "Number of days of data to retain", required = true) 
            @RequestParam int retentionDays) {
        
        analyticsService.cleanupOldAnalytics(retentionDays);
        return ResponseEntity.ok(String.format("Cleanup completed. Retained data for the last %d days.", retentionDays));
    }
}
