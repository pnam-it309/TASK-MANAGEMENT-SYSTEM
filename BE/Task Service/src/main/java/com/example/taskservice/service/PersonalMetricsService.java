package com.example.taskservice.service;

import com.example.taskservice.model.dto.PersonalMetricsResponse;

import java.time.LocalDate;

public interface PersonalMetricsService {
    PersonalMetricsResponse getPersonalMetrics(Long userId, LocalDate startDate, LocalDate endDate);
    
    PersonalMetricsResponse getPersonalMetrics(Long userId, String period); // period: "week", "month", "year"
}
