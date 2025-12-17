package com.example.taskservice.controller;

import com.example.taskservice.model.dto.PersonalMetricsResponse;
import com.example.taskservice.service.PersonalMetricsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/users/{userId}/metrics")
@RequiredArgsConstructor
@Tag(name = "Personal Metrics", description = "APIs for personal performance metrics and analytics")
public class PersonalMetricsController {

    private final PersonalMetricsService metricsService;

    @GetMapping("/period")
    @Operation(summary = "Get personal metrics for a specific date range")
    public ResponseEntity<PersonalMetricsResponse> getPersonalMetrics(
            @Parameter(description = "User ID", required = true)
            @PathVariable Long userId,
            
            @Parameter(description = "Start date (yyyy-MM-dd)", required = true)
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            
            @Parameter(description = "End date (yyyy-MM-dd)", required = true)
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        
        return ResponseEntity.ok(metricsService.getPersonalMetrics(userId, startDate, endDate));
    }

    @GetMapping
    @Operation(summary = "Get personal metrics for a predefined period",
               description = "Get metrics for a predefined period: 'week', 'month', or 'year'")
    public ResponseEntity<PersonalMetricsResponse> getPersonalMetricsForPeriod(
            @Parameter(description = "User ID", required = true)
            @PathVariable Long userId,
            
            @Parameter(description = "Time period: 'week', 'month', or 'year' (default: 'month')", 
                      required = false, 
                      example = "month")
            @RequestParam(defaultValue = "month") String period) {
        
        return ResponseEntity.ok(metricsService.getPersonalMetrics(userId, period));
    }

    @GetMapping("/current")
    @Operation(summary = "Get personal metrics for the current period",
              description = "Get metrics for the current week/month/year based on the specified period")
    public ResponseEntity<PersonalMetricsResponse> getCurrentPeriodMetrics(
            @Parameter(description = "User ID", required = true)
            @PathVariable Long userId,
            
            @Parameter(description = "Time period: 'week', 'month', or 'year' (default: 'month')", 
                      required = false, 
                      example = "month")
            @RequestParam(defaultValue = "month") String period) {
        
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = switch (period.toLowerCase()) {
            case "week" -> endDate.minusWeeks(1);
            case "month" -> endDate.withDayOfMonth(1);
            case "year" -> endDate.withDayOfYear(1);
            default -> throw new IllegalArgumentException("Invalid period. Use 'week', 'month', or 'year'.");
        };
        
        return ResponseEntity.ok(metricsService.getPersonalMetrics(userId, startDate, endDate));
    }
}
