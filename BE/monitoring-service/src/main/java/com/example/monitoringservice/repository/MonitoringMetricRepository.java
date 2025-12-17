package com.example.monitoringservice.repository;

import com.example.monitoringservice.model.MonitoringMetric;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface MonitoringMetricRepository extends JpaRepository<MonitoringMetric, Long> {
    
    List<MonitoringMetric> findByNameAndRecordedAtBetween(
        String name, 
        LocalDateTime startDate, 
        LocalDateTime endDate
    );
    
    @Query("SELECT m FROM MonitoringMetric m WHERE " +
           "m.recordedAt >= :startDate AND m.recordedAt <= :endDate " +
           "AND m.serviceName = :serviceName")
    List<MonitoringMetric> findByServiceAndDateRange(
        @Param("serviceName") String serviceName,
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate
    );
    
    @Query("SELECT m FROM MonitoringMetric m WHERE " +
           "m.recordedAt >= :startDate AND m.recordedAt <= :endDate " +
           "AND m.type = :type")
    List<MonitoringMetric> findByTypeAndDateRange(
        @Param("type") String type,
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate
    );
}
