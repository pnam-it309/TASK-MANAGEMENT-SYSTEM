package com.example.analyticsservice.repository;

import com.example.analyticsservice.model.UserAnalytics;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserAnalyticsRepository extends MongoRepository<UserAnalytics, String> {
    
    Optional<UserAnalytics> findByUserIdAndDateAndPeriod(Long userId, LocalDate date, String period);
    
    List<UserAnalytics> findByUserIdAndDateBetween(Long userId, LocalDate startDate, LocalDate endDate);
    
    List<UserAnalytics> findByDateBetween(LocalDate startDate, LocalDate endDate);
    
    List<UserAnalytics> findByUserIdAndPeriodOrderByDateDesc(Long userId, String period);
    
    List<UserAnalytics> findByDateBefore(LocalDate date);
}
