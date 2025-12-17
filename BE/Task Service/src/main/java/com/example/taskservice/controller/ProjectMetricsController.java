package com.example.taskservice.controller;

import com.example.taskservice.model.dto.ProjectMetricsResponse;
import com.example.taskservice.model.entity.TaskEntity;
import com.example.taskservice.service.ProjectMetricsService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/projects/{projectId}")
public class ProjectMetricsController {
    private final ProjectMetricsService metricsService;

    public ProjectMetricsController(ProjectMetricsService metricsService) {
        this.metricsService = metricsService;
    }

    @GetMapping("/metrics")
    public ResponseEntity<ProjectMetricsResponse> getMetrics(@PathVariable Long projectId) {
        return ResponseEntity.ok(metricsService.getMetrics(projectId));
    }

    @GetMapping("/tasks/overdue")
    public ResponseEntity<List<TaskEntity>> listOverdue(@PathVariable Long projectId) {
        return ResponseEntity.ok(metricsService.listOverdue(projectId));
    }
}
