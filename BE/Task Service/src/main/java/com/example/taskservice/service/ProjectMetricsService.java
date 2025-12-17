package com.example.taskservice.service;

import com.example.taskservice.model.dto.ProjectMetricsResponse;
import com.example.taskservice.model.entity.Status;
import com.example.taskservice.model.entity.TaskEntity;
import com.example.taskservice.repository.TaskRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

@Service
public class ProjectMetricsService {
    private final TaskRepository taskRepository;

    public ProjectMetricsService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    public ProjectMetricsResponse getMetrics(Long projectId) {
        long total = taskRepository.countByProjectId(projectId);
        long completed = taskRepository.countByProjectIdAndStatus(projectId, Status.DONE);
        long inProgress = taskRepository.countByProjectIdAndStatusIn(projectId, Arrays.asList(Status.IN_PROGRESS, Status.REVIEW));
        long todo = taskRepository.countByProjectIdAndStatus(projectId, Status.TODO);
        long overdue = taskRepository.countByProjectIdAndDueDateBeforeAndStatusNotIn(projectId, LocalDate.now(), Arrays.asList(Status.DONE, Status.CANCELLED));

        BigDecimal completionRate = total == 0 ? BigDecimal.ZERO : BigDecimal.valueOf((completed * 100.0) / total).setScale(2, RoundingMode.HALF_UP);

        List<TaskEntity> tasks = taskRepository.findByProjectId(projectId);
        BigDecimal avgProgress = BigDecimal.ZERO;
        if (!tasks.isEmpty()) {
            BigDecimal sum = tasks.stream()
                    .map(t -> t.getProgress() == null ? BigDecimal.ZERO : t.getProgress())
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            avgProgress = sum.divide(BigDecimal.valueOf(tasks.size()), 2, RoundingMode.HALF_UP);
        }

        ProjectMetricsResponse res = new ProjectMetricsResponse();
        res.setTotalTasks(total);
        res.setCompletedTasks(completed);
        res.setInProgressTasks(inProgress);
        res.setTodoTasks(todo);
        res.setOverdueTasks(overdue);
        res.setCompletionRate(completionRate);
        res.setAverageProgress(avgProgress);
        return res;
    }

    public List<TaskEntity> listOverdue(Long projectId) {
        return taskRepository.findByProjectIdAndDueDateBeforeAndStatusNotInOrderByDueDateAsc(projectId, LocalDate.now(), Arrays.asList(Status.DONE, Status.CANCELLED));
    }
}
