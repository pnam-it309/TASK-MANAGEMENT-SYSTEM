package com.example.analyticsservice.controller;

import com.example.analyticsservice.model.ProjectAnalytics;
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

@Tag(name = "Project Analytics", description = "APIs for project analytics and statistics")
@RestController
@RequestMapping("/api/analytics/projects")
@RequiredArgsConstructor
public class ProjectAnalyticsController extends BaseController {

    private final AnalyticsService analyticsService;

    @Operation(summary = "Get project analytics for a specific date and period",
               description = "Retrieves analytics for a project for a specific date and period (daily, weekly, monthly)")
    @GetMapping("/{projectId}")
    public ResponseEntity<ProjectAnalytics> getProjectAnalytics(
            @Parameter(description = "Project ID", required = true) @PathVariable Long projectId,
            @Parameter(description = "Date in yyyy-MM-dd format") 
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @Parameter(description = "Period: daily, weekly, or monthly", required = true) 
            @RequestParam(defaultValue = "weekly") String period) {
        
        LocalDate targetDate = date != null ? date : LocalDate.now();
        ProjectAnalytics analytics = analyticsService.getProjectAnalytics(projectId, targetDate, period);
        return ResponseEntity.ok(analytics);
    }

    @Operation(summary = "Get project analytics history for a date range",
               description = "Retrieves historical analytics for a project within the specified date range")
    @GetMapping("/{projectId}/history")
    public ResponseEntity<List<ProjectAnalytics>> getProjectAnalyticsHistory(
            @Parameter(description = "Project ID", required = true) @PathVariable Long projectId,
            @Parameter(description = "Start date in yyyy-MM-dd format") 
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @Parameter(description = "End date in yyyy-MM-dd format") 
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @Parameter(description = "Period: daily, weekly, or monthly", required = true) 
            @RequestParam(defaultValue = "weekly") String period) {
        
        List<ProjectAnalytics> analytics = analyticsService.getProjectAnalyticsHistory(projectId, startDate, endDate, period);
        return ResponseEntity.ok(analytics);
    }

    @Operation(summary = "Generate project analytics",
               description = "Manually triggers the generation of project analytics for a specific date range")
    @PostMapping("/{projectId}/generate")
    public ResponseEntity<ProjectAnalytics> generateProjectAnalytics(
            @Parameter(description = "Project ID", required = true) @PathVariable Long projectId,
            @Parameter(description = "Start date in yyyy-MM-dd format") 
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @Parameter(description = "End date in yyyy-MM-dd format") 
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @Parameter(description = "Period: daily, weekly, or monthly", required = true) 
            @RequestParam(defaultValue = "weekly") String period) {
        
        ProjectAnalytics analytics = analyticsService.generateProjectAnalytics(projectId, startDate, endDate, period);
        return ResponseEntity.ok(analytics);
    }
}
