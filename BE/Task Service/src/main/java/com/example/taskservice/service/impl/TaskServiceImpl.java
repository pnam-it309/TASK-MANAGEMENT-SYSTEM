package com.example.taskservice.service.impl;

import com.example.taskservice.client.NotificationClient;
import com.example.taskservice.model.dto.CreateTaskRequest;
import com.example.taskservice.model.dto.UpdateTaskRequest;
import com.example.taskservice.model.entity.Status;
import com.example.taskservice.model.entity.TaskEntity;
import com.example.taskservice.repository.TaskRepository;
import com.example.taskservice.service.ITaskService;
import com.example.taskservice.util.PriorityScoreCalculator;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional
public class TaskServiceImpl implements ITaskService {
    private final TaskRepository taskRepository;
    private final NotificationClient notificationClient;

    public TaskServiceImpl(TaskRepository taskRepository, NotificationClient notificationClient) {
        this.taskRepository = taskRepository;
        this.notificationClient = notificationClient;
    }

    @Override
    public TaskEntity createTask(Long projectId, CreateTaskRequest req, Long reporterId) {
        TaskEntity t = new TaskEntity();
        t.setProjectId(projectId);
        t.setReporterId(reporterId);
        t.setTitle(req.getTitle());
        t.setDescription(req.getDescription());
        t.setAssigneeId(req.getAssigneeId());
        t.setPriority(req.getPriority());
        t.setTaskType(req.getTaskType());
        t.setDueDate(req.getDueDate());
        t.setEstimatedHours(req.getEstimatedHours());
        t.setStartDate(req.getStartDate());

        List<String> tags = req.getTags();
        if (tags != null && !tags.isEmpty()) {
            String json = "[\"" + String.join("\",\"", tags) + "\"]";
            t.setTags(json);
        }

        BigDecimal score = PriorityScoreCalculator.calculate(
                req.getPriority(), req.getTaskType(), req.getTags(), req.getDueDate(), req.getEstimatedHours()
        );
        t.setCalculatedPriorityScore(score);

        TaskEntity saved = taskRepository.save(t);
        maybeNotifyImportant(saved, null);
        return saved;
    }

    @Override
    public TaskEntity updateTask(Long id, UpdateTaskRequest req) {
        TaskEntity t = taskRepository.findById(id).orElseThrow();
        
        // Store old status for change detection
        Status oldStatus = t.getStatus();
        boolean statusChanged = false;

        if (req.getTitle() != null) t.setTitle(req.getTitle());
        if (req.getDescription() != null) t.setDescription(req.getDescription());
        if (req.getAssigneeId() != null) t.setAssigneeId(req.getAssigneeId());
        if (req.getPriority() != null) t.setPriority(req.getPriority());
        if (req.getTaskType() != null) t.setTaskType(req.getTaskType());
        if (req.getDueDate() != null) t.setDueDate(req.getDueDate());
        if (req.getEstimatedHours() != null) t.setEstimatedHours(req.getEstimatedHours());
        if (req.getActualHours() != null) t.setActualHours(req.getActualHours());
        if (req.getStartDate() != null) t.setStartDate(req.getStartDate());
        if (req.getEndDate() != null) t.setEndDate(req.getEndDate());
        if (req.getStatus() != null && !req.getStatus().equals(oldStatus)) {
            t.setStatus(req.getStatus());
            statusChanged = true;
        }
        if (req.getProgress() != null) t.setProgress(req.getProgress());

        if (req.getTags() != null) {
            List<String> tags = req.getTags();
            String json = (tags == null || tags.isEmpty()) ? null : "[\"" + String.join("\",\"", tags) + "\"]";
            t.setTags(json);
        }

        BigDecimal oldScore = t.getCalculatedPriorityScore();
        BigDecimal newScore = PriorityScoreCalculator.calculate(
                t.getPriority(), t.getTaskType(), req.getTags(), t.getDueDate(), t.getEstimatedHours()
        );
        t.setCalculatedPriorityScore(newScore);

        TaskEntity saved = taskRepository.save(t);
        
        // Notify about important changes
        maybeNotifyImportant(saved, oldScore);
        
        // Notify about status change if needed
        if (statusChanged && isSignificantStatusChange(oldStatus, saved.getStatus())) {
            notifyStatusChange(saved, oldStatus);
        }
        
        return saved;
    }

    @Override
    public List<TaskEntity> listByPriority(Long projectId) {
        return taskRepository.findByProjectIdOrderByCalculatedPriorityScoreDesc(projectId);
    }

    @Override
    public List<TaskEntity> listByCreatedAt(Long projectId) {
        return taskRepository.findByProjectIdOrderByCreatedAtDesc(projectId);
    }

    private void notifyStatusChange(TaskEntity task, Status oldStatus) {
        // Notify both assignee and reporter about status change
        if (task.getAssigneeId() != null) {
            notificationClient.notifyStatusChange(task, oldStatus, task.getAssigneeId());
        }
        if (task.getReporterId() != null && 
            (task.getAssigneeId() == null || !task.getAssigneeId().equals(task.getReporterId()))) {
            notificationClient.notifyStatusChange(task, oldStatus, task.getReporterId());
        }
    }
    
    private boolean isSignificantStatusChange(Status oldStatus, Status newStatus) {
        // Only notify for certain status transitions
        return (oldStatus == Status.TODO && newStatus == Status.IN_PROGRESS) ||
               (oldStatus == Status.IN_PROGRESS && newStatus == Status.REVIEW) ||
               (oldStatus == Status.REVIEW && newStatus == Status.DONE) ||
               (oldStatus == Status.IN_PROGRESS && newStatus == Status.DONE) ||
               (newStatus == Status.CANCELLED);
    }
    
    private void maybeNotifyImportant(TaskEntity task, BigDecimal previousScore) {
        double threshold = 80.0;
        double newVal = task.getCalculatedPriorityScore() == null ? 0.0 : task.getCalculatedPriorityScore().doubleValue();
        double oldVal = previousScore == null ? 0.0 : previousScore.doubleValue();
        if (newVal >= threshold && oldVal < threshold) {
            notificationClient.notifyImportantTask(task);
        }
    }
}
