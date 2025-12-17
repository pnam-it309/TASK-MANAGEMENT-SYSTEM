package com.example.taskservice.controller;

import com.example.taskservice.model.dto.CreateSubtaskRequest;
import com.example.taskservice.model.dto.UpdateSubtaskRequest;
import com.example.taskservice.model.entity.SubtaskEntity;
import com.example.taskservice.service.SubtaskService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api")
public class SubtaskController {
    private final SubtaskService subtaskService;

    public SubtaskController(SubtaskService subtaskService) {
        this.subtaskService = subtaskService;
    }

    @PostMapping("/tasks/{taskId}/subtasks")
    public ResponseEntity<SubtaskEntity> create(@PathVariable Long taskId,
                                                @Valid @RequestBody CreateSubtaskRequest request) {
        SubtaskEntity saved = subtaskService.create(taskId, request);
        return ResponseEntity.created(URI.create("/api/subtasks/" + saved.getId())).body(saved);
    }

    @GetMapping("/tasks/{taskId}/subtasks")
    public ResponseEntity<List<SubtaskEntity>> list(@PathVariable Long taskId) {
        return ResponseEntity.ok(subtaskService.list(taskId));
    }

    @PatchMapping("/subtasks/{id}")
    public ResponseEntity<SubtaskEntity> update(@PathVariable Long id,
                                                @Valid @RequestBody UpdateSubtaskRequest request) {
        return ResponseEntity.ok(subtaskService.update(id, request));
    }
}
