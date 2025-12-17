package com.example.taskservice.model.dto;

import com.example.taskservice.model.entity.Priority;
import com.example.taskservice.model.entity.Status;
import com.example.taskservice.model.entity.TaskType;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.LocalDate;

public class TaskResponse {
    private Long id;
    private Long projectId;
    private String title;
    private String description;
    private Status status;
    private Priority priority;
    private TaskType taskType;
    private Long assigneeId;
    private Long reporterId;
    private LocalDate dueDate;
    private BigDecimal estimatedHours;
    private BigDecimal calculatedPriorityScore;
    private OffsetDateTime createdAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getProjectId() { return projectId; }
    public void setProjectId(Long projectId) { this.projectId = projectId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
    public Priority getPriority() { return priority; }
    public void setPriority(Priority priority) { this.priority = priority; }
    public TaskType getTaskType() { return taskType; }
    public void setTaskType(TaskType taskType) { this.taskType = taskType; }
    public Long getAssigneeId() { return assigneeId; }
    public void setAssigneeId(Long assigneeId) { this.assigneeId = assigneeId; }
    public Long getReporterId() { return reporterId; }
    public void setReporterId(Long reporterId) { this.reporterId = reporterId; }
    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
    public BigDecimal getEstimatedHours() { return estimatedHours; }
    public void setEstimatedHours(BigDecimal estimatedHours) { this.estimatedHours = estimatedHours; }
    public BigDecimal getCalculatedPriorityScore() { return calculatedPriorityScore; }
    public void setCalculatedPriorityScore(BigDecimal calculatedPriorityScore) { this.calculatedPriorityScore = calculatedPriorityScore; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }
}
