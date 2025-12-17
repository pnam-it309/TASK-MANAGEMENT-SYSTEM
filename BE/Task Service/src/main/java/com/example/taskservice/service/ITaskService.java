package com.example.taskservice.service;

import com.example.taskservice.model.dto.CreateTaskRequest;
import com.example.taskservice.model.dto.UpdateTaskRequest;
import com.example.taskservice.model.entity.TaskEntity;

import java.util.List;

public interface ITaskService {
    TaskEntity createTask(Long projectId, CreateTaskRequest req, Long reporterId);
    TaskEntity updateTask(Long id, UpdateTaskRequest req);
    List<TaskEntity> listByPriority(Long projectId);
    List<TaskEntity> listByCreatedAt(Long projectId);
}
