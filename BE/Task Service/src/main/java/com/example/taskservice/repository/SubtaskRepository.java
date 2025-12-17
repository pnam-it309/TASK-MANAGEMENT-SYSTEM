package com.example.taskservice.repository;

import com.example.taskservice.model.entity.SubtaskEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SubtaskRepository extends JpaRepository<SubtaskEntity, Long> {
    List<SubtaskEntity> findByTaskIdOrderByPositionAscCreatedAtAsc(Long taskId);
    long countByTaskId(Long taskId);
    long countByTaskIdAndIsCompletedTrue(Long taskId);
}
