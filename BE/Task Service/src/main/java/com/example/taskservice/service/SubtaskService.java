package com.example.taskservice.service;

import com.example.taskservice.model.dto.CreateSubtaskRequest;
import com.example.taskservice.model.dto.UpdateSubtaskRequest;
import com.example.taskservice.model.entity.SubtaskEntity;
import com.example.taskservice.model.entity.TaskEntity;
import com.example.taskservice.repository.SubtaskRepository;
import com.example.taskservice.repository.TaskRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
public class SubtaskService {
    private final SubtaskRepository subtaskRepository;
    private final TaskRepository taskRepository;

    public SubtaskService(SubtaskRepository subtaskRepository, TaskRepository taskRepository) {
        this.subtaskRepository = subtaskRepository;
        this.taskRepository = taskRepository;
    }

    @Transactional
    public SubtaskEntity create(Long taskId, CreateSubtaskRequest req) {
        // ensure parent exists
        TaskEntity parent = taskRepository.findById(taskId).orElseThrow();
        SubtaskEntity st = new SubtaskEntity();
        st.setTaskId(taskId);
        st.setTitle(req.getTitle());
        st.setDescription(req.getDescription());
        // position: append to end
        long count = subtaskRepository.countByTaskId(taskId);
        st.setPosition((int) count);
        SubtaskEntity saved = subtaskRepository.save(st);
        recalcAndUpdateParentProgress(parent);
        return saved;
    }

    public List<SubtaskEntity> list(Long taskId) {
        return subtaskRepository.findByTaskIdOrderByPositionAscCreatedAtAsc(taskId);
    }

    @Transactional
    public SubtaskEntity update(Long id, UpdateSubtaskRequest req) {
        SubtaskEntity st = subtaskRepository.findById(id).orElseThrow();
        if (req.getTitle() != null) st.setTitle(req.getTitle());
        if (req.getDescription() != null) st.setDescription(req.getDescription());
        if (req.getIsCompleted() != null) st.setIsCompleted(req.getIsCompleted());
        if (req.getPosition() != null) st.setPosition(req.getPosition());
        SubtaskEntity saved = subtaskRepository.save(st);
        TaskEntity parent = taskRepository.findById(saved.getTaskId()).orElseThrow();
        recalcAndUpdateParentProgress(parent);
        return saved;
    }

    private void recalcAndUpdateParentProgress(TaskEntity parent) {
        long total = subtaskRepository.countByTaskId(parent.getId());
        long done = subtaskRepository.countByTaskIdAndIsCompletedTrue(parent.getId());
        BigDecimal progress = total == 0
                ? BigDecimal.ZERO
                : BigDecimal.valueOf(done * 100.0 / total).setScale(2, RoundingMode.HALF_UP);
        parent.setProgress(progress);
        taskRepository.save(parent);
    }
}
