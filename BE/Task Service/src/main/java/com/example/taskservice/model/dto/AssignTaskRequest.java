package com.example.taskservice.model.dto;

import jakarta.validation.constraints.NotNull;

public class AssignTaskRequest {
    @NotNull
    private Long assigneeId;

    public Long getAssigneeId() { return assigneeId; }
    public void setAssigneeId(Long assigneeId) { this.assigneeId = assigneeId; }
}
