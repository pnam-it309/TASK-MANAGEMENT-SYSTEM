package com.example.taskservice.controller;

import com.example.taskservice.model.dto.AssignTaskRequest;
import com.example.taskservice.model.dto.WorkloadItem;
import com.example.taskservice.model.entity.TaskEntity;
import com.example.taskservice.service.TaskService;
import com.example.taskservice.service.WorkloadService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/projects/{projectId}")
public class WorkloadController {
    private final WorkloadService workloadService;
    private final TaskService taskService;

    public WorkloadController(WorkloadService workloadService, TaskService taskService) {
        this.workloadService = workloadService;
        this.taskService = taskService;
    }

    @GetMapping("/tasks/unassigned")
    public ResponseEntity<List<TaskEntity>> listUnassigned(@PathVariable Long projectId) {
        return ResponseEntity.ok(workloadService.listUnassigned(projectId));
    }

    @GetMapping("/workload")
    public ResponseEntity<List<WorkloadItem>> workload(@PathVariable Long projectId) {
        return ResponseEntity.ok(workloadService.workloadByAssignee(projectId));
    }

    @PostMapping("/tasks/{taskId}/assign")
    public ResponseEntity<TaskEntity> assign(@PathVariable Long projectId,
                                             @PathVariable Long taskId,
                                             @Valid @RequestBody AssignTaskRequest request) {
        // reuse update to set assignee and trigger notification
        return ResponseEntity.ok(taskService.updateTask(taskId, toUpdateRequest(request)));
    }

    private com.example.taskservice.model.dto.UpdateTaskRequest toUpdateRequest(AssignTaskRequest req) {
        com.example.taskservice.model.dto.UpdateTaskRequest u = new com.example.taskservice.model.dto.UpdateTaskRequest();
        u.setAssigneeId(req.getAssigneeId());
        return u;
    }
}
