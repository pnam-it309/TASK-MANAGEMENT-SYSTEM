package com.example.taskservice.repository;

import com.example.taskservice.model.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<UserEntity, Long> {
    Optional<UserEntity> findById(Long id);
    boolean existsByEmail(String email);
    Optional<UserEntity> findByEmail(String email);
}
