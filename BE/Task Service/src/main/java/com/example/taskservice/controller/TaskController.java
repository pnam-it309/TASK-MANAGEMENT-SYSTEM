package com.example.taskservice.controller;

import com.example.taskservice.model.dto.CreateTaskRequest;
import com.example.taskservice.model.dto.UpdateTaskRequest;
import com.example.taskservice.model.dto.TaskResponse;
import com.example.taskservice.model.entity.TaskEntity;
import com.example.taskservice.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api")
public class TaskController {
    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @PostMapping("/projects/{projectId}/tasks")
    public ResponseEntity<TaskResponse> createTask(@PathVariable Long projectId,
                                                   @RequestHeader(name = "X-User-Id") Long reporterId,
                                                   @Valid @RequestBody CreateTaskRequest request) {
        TaskEntity saved = taskService.createTask(projectId, request, reporterId);
        TaskResponse res = toResponse(saved);
        return ResponseEntity.created(URI.create("/api/tasks/" + saved.getId())).body(res);
    }

    @PutMapping("/tasks/{id}")
    public ResponseEntity<TaskResponse> updateTask(@PathVariable Long id,
                                                   @Valid @RequestBody UpdateTaskRequest request) {
        TaskEntity saved = taskService.updateTask(id, request);
        return ResponseEntity.ok(toResponse(saved));
    }

    @GetMapping("/projects/{projectId}/tasks")
    public ResponseEntity<List<TaskResponse>> listTasks(@PathVariable Long projectId,
                                                        @RequestParam(defaultValue = "priority") String orderBy) {
        List<TaskEntity> list = "createdAt".equalsIgnoreCase(orderBy)
                ? taskService.listByCreatedAt(projectId)
                : taskService.listByPriority(projectId);
        List<TaskResponse> res = list.stream().map(this::toResponse).toList();
        return ResponseEntity.ok(res);
    }

    private TaskResponse toResponse(TaskEntity t) {
        TaskResponse r = new TaskResponse();
        r.setId(t.getId());
        r.setProjectId(t.getProjectId());
        r.setTitle(t.getTitle());
        r.setDescription(t.getDescription());
        r.setStatus(t.getStatus());
        r.setPriority(t.getPriority());
        r.setTaskType(t.getTaskType());
        r.setAssigneeId(t.getAssigneeId());
        r.setReporterId(t.getReporterId());
        r.setDueDate(t.getDueDate());
        r.setEstimatedHours(t.getEstimatedHours());
        r.setCalculatedPriorityScore(t.getCalculatedPriorityScore());
        r.setCreatedAt(t.getCreatedAt());
        return r;
    }
}
