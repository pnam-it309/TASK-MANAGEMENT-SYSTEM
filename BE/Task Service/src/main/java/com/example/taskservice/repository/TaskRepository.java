package com.example.taskservice.repository;

import com.example.taskservice.model.entity.TaskEntity;
import com.example.taskservice.model.entity.Status;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface TaskRepository extends JpaRepository<TaskEntity, Long> {
    List<TaskEntity> findByProjectIdOrderByCalculatedPriorityScoreDesc(Long projectId);
    List<TaskEntity> findByProjectIdOrderByCreatedAtDesc(Long projectId);
    List<TaskEntity> findByProjectId(Long projectId);
    List<TaskEntity> findByProjectIdAndAssigneeIdIsNullOrderByCalculatedPriorityScoreDesc(Long projectId);
    List<TaskEntity> findByProjectIdAndAssigneeId(Long projectId, Long assigneeId);

    long countByProjectId(Long projectId);
    long countByProjectIdAndStatus(Long projectId, Status status);
    long countByProjectIdAndStatusIn(Long projectId, List<Status> statuses);
    long countByProjectIdAndDueDateBeforeAndStatusNotIn(Long projectId, LocalDate date, List<Status> statuses);
    long countByProjectIdAndAssigneeId(Long projectId, Long assigneeId);
    long countByProjectIdAndAssigneeIdAndStatusIn(Long projectId, Long assigneeId, List<Status> statuses);
    long countByProjectIdAndAssigneeIdAndDueDateBeforeAndStatusNotIn(Long projectId, Long assigneeId, LocalDate date, List<Status> statuses);

    List<TaskEntity> findByProjectIdAndDueDateBeforeAndStatusNotInOrderByDueDateAsc(Long projectId, LocalDate date, List<Status> statuses);

    // Due-soon: between [start, end], excluding terminal statuses
    List<TaskEntity> findByDueDateBetweenAndStatusNotIn(LocalDate startInclusive, LocalDate endInclusive, List<Status> excludedStatuses);

    // Overdue: due_date before given date, excluding terminal statuses
    List<TaskEntity> findByDueDateBeforeAndStatusNotIn(LocalDate date, List<Status> excludedStatuses);

    List<TaskEntity> findByProjectIdAndCreatedAtBetween(Long projectId, java.time.OffsetDateTime start, java.time.OffsetDateTime end);

    List<TaskEntity> findByAssigneeIdAndCreatedAtBetween(Long assigneeId, java.time.OffsetDateTime start, java.time.OffsetDateTime end);
}
