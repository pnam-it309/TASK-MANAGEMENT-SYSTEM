package com.example.taskservice.model.dto;

import com.example.taskservice.model.entity.Priority;
import com.example.taskservice.model.entity.TaskType;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class CreateTaskRequest {
    @NotBlank
    @Size(max = 200)
    private String title;

    private String description;

    private Long assigneeId;

    private Priority priority = Priority.MEDIUM;

    private TaskType taskType = TaskType.TASK;

    private List<@NotBlank String> tags;

    @FutureOrPresent(message = "dueDate must be today or in the future")
    private LocalDate dueDate;

    @DecimalMin(value = "0.0", inclusive = true)
    @DecimalMax(value = "999.9", inclusive = true)
    private BigDecimal estimatedHours;

    private LocalDate startDate;

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Long getAssigneeId() { return assigneeId; }
    public void setAssigneeId(Long assigneeId) { this.assigneeId = assigneeId; }
    public Priority getPriority() { return priority; }
    public void setPriority(Priority priority) { this.priority = priority; }
    public TaskType getTaskType() { return taskType; }
    public void setTaskType(TaskType taskType) { this.taskType = taskType; }
    public List<String> getTags() { return tags; }
    public void setTags(List<String> tags) { this.tags = tags; }
    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
    public BigDecimal getEstimatedHours() { return estimatedHours; }
    public void setEstimatedHours(BigDecimal estimatedHours) { this.estimatedHours = estimatedHours; }
    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
}
