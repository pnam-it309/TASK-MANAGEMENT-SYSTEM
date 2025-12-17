package com.example.analyticsservice.client;

import com.example.analyticsservice.dto.task.TaskDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@FeignClient(name = "task-service")
public interface TaskServiceClient {
    
    @GetMapping("/api/tasks/{id}")
    TaskDto getTaskById(@PathVariable("id") Long id);
    
    @GetMapping("/api/tasks")
    List<TaskDto> getTasksByAssigneeAndDateRange(
            @RequestParam("assigneeId") Long assigneeId,
            @RequestParam("startDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam("endDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate
    );
    
    @GetMapping("/api/tasks/project/{projectId}")
    List<TaskDto> getTasksByProjectAndDateRange(
            @PathVariable("projectId") Long projectId,
            @RequestParam(value = "startDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(value = "endDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate
    );
    
    @GetMapping("/api/tasks/stats")
    Map<String, Object> getTaskStats(
            @RequestParam(value = "projectId", required = false) Long projectId,
            @RequestParam(value = "assigneeId", required = false) Long assigneeId,
            @RequestParam(value = "startDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(value = "endDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate
    );
}
