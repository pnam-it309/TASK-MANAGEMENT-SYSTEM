package com.example.taskservice.model.dto;

import jakarta.validation.constraints.Size;

public class UpdateSubtaskRequest {
    @Size(max = 200)
    private String title;
    private String description;
    private Boolean isCompleted;
    private Integer position;

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Boolean getIsCompleted() { return isCompleted; }
    public void setIsCompleted(Boolean isCompleted) { this.isCompleted = isCompleted; }
    public Integer getPosition() { return position; }
    public void setPosition(Integer position) { this.position = position; }
}
