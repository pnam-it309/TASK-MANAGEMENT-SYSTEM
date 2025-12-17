package com.example.taskservice.service;

import com.example.taskservice.model.dto.WorkloadItem;
import com.example.taskservice.model.entity.Status;
import com.example.taskservice.model.entity.TaskEntity;
import com.example.taskservice.repository.TaskRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class WorkloadService {
    private final TaskRepository taskRepository;

    public WorkloadService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    public List<TaskEntity> listUnassigned(Long projectId) {
        return taskRepository.findByProjectIdAndAssigneeIdIsNullOrderByCalculatedPriorityScoreDesc(projectId);
    }

    public List<WorkloadItem> workloadByAssignee(Long projectId) {
        List<TaskEntity> tasks = taskRepository.findByProjectId(projectId);
        Map<Long, List<TaskEntity>> byAssignee = tasks.stream()
                .filter(t -> t.getAssigneeId() != null)
                .collect(Collectors.groupingBy(TaskEntity::getAssigneeId));

        List<WorkloadItem> list = new ArrayList<>();
        LocalDate today = LocalDate.now();
        for (Map.Entry<Long, List<TaskEntity>> e : byAssignee.entrySet()) {
            Long assigneeId = e.getKey();
            List<TaskEntity> userTasks = e.getValue();
            long total = userTasks.size();
            long inProgress = userTasks.stream().filter(t -> t.getStatus() == Status.IN_PROGRESS || t.getStatus() == Status.REVIEW).count();
            long overdue = userTasks.stream().filter(t -> t.getDueDate() != null && t.getDueDate().isBefore(today) && t.getStatus() != Status.DONE && t.getStatus() != Status.CANCELLED).count();
            list.add(new WorkloadItem(assigneeId, total, inProgress, overdue));
        }
        list.sort(Comparator.comparingLong(WorkloadItem::getOverdue).reversed().thenComparingLong(WorkloadItem::getTotal).reversed());
        return list;
    }
}
