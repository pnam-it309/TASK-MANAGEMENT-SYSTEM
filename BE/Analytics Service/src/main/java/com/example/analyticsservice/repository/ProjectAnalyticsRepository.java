package com.example.analyticsservice.repository;

import com.example.analyticsservice.model.ProjectAnalytics;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface ProjectAnalyticsRepository extends MongoRepository<ProjectAnalytics, String> {
    
    Optional<ProjectAnalytics> findByProjectIdAndPeriodAndStartDate(Long projectId, String period, LocalDate startDate);
    
    List<ProjectAnalytics> findByProjectIdAndStartDateBetween(Long projectId, LocalDate startDate, LocalDate endDate);
    
    List<ProjectAnalytics> findByProjectIdAndPeriodOrderByStartDateDesc(Long projectId, String period);
    
    List<ProjectAnalytics> findByPeriodAndStartDateBetween(String period, LocalDate startDate, LocalDate endDate);
    
    List<ProjectAnalytics> findByEndDateBefore(LocalDate date);
}
