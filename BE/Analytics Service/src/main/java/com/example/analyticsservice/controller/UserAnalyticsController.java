package com.example.analyticsservice.controller;

import com.example.analyticsservice.model.UserAnalytics;
import com.example.analyticsservice.service.AnalyticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@Tag(name = "User Analytics", description = "APIs for user analytics and statistics")
@RestController
@RequestMapping("/api/analytics/users")
@RequiredArgsConstructor
public class UserAnalyticsController extends BaseController {

    private final AnalyticsService analyticsService;

    @Operation(summary = "Get user analytics for a specific date and period",
               description = "Retrieves analytics for a user for a specific date and period (daily, weekly, monthly)")
    @GetMapping("/{userId}")
    public ResponseEntity<UserAnalytics> getUserAnalytics(
            @Parameter(description = "User ID", required = true) @PathVariable Long userId,
            @Parameter(description = "Date in yyyy-MM-dd format") 
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @Parameter(description = "Period: daily, weekly, or monthly", required = true) 
            @RequestParam(defaultValue = "daily") String period) {
        
        LocalDate targetDate = date != null ? date : LocalDate.now();
        UserAnalytics analytics = analyticsService.getUserAnalytics(userId, targetDate, period);
        return ResponseEntity.ok(analytics);
    }

    @Operation(summary = "Get user analytics history for a date range",
               description = "Retrieves historical analytics for a user within the specified date range")
    @GetMapping("/{userId}/history")
    public ResponseEntity<List<UserAnalytics>> getUserAnalyticsHistory(
            @Parameter(description = "User ID", required = true) @PathVariable Long userId,
            @Parameter(description = "Start date in yyyy-MM-dd format") 
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @Parameter(description = "End date in yyyy-MM-dd format") 
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @Parameter(description = "Period: daily, weekly, or monthly", required = true) 
            @RequestParam(defaultValue = "daily") String period) {
        
        List<UserAnalytics> analytics = analyticsService.getUserAnalyticsHistory(userId, startDate, endDate, period);
        return ResponseEntity.ok(analytics);
    }

    @Operation(summary = "Get team analytics",
               description = "Retrieves analytics for all users in a team for the specified date range")
    @GetMapping("/team/{teamId}")
    public ResponseEntity<List<UserAnalytics>> getTeamAnalytics(
            @Parameter(description = "Team ID", required = true) @PathVariable Long teamId,
            @Parameter(description = "Start date in yyyy-MM-dd format") 
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @Parameter(description = "End date in yyyy-MM-dd format") 
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @Parameter(description = "Period: daily, weekly, or monthly", required = true) 
            @RequestParam(defaultValue = "weekly") String period) {
        
        List<UserAnalytics> analytics = analyticsService.getTeamAnalytics(teamId, startDate, endDate, period);
        return ResponseEntity.ok(analytics);
    }
}
