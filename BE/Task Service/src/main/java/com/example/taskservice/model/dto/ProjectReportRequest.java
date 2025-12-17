package com.example.taskservice.model.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;

@Data
@Schema(description = "Request object for generating project reports")
public class ProjectReportRequest {
    @Schema(description = "Start date for the report period", example = "2023-01-01")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate startDate;
    
    @Schema(description = "End date for the report period", example = "2023-12-31")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate endDate;
    
    @Schema(description = "Type of report to generate", 
            example = "SUMMARY", 
            allowableValues = {"SUMMARY", "TASKS_BY_STATUS", "TASKS_BY_PRIORITY", "TASKS_BY_ASSIGNEE"})
    private String reportType;
    
    @Schema(description = "Format of the exported file", 
            example = "PDF", 
            allowableValues = {"PDF", "EXCEL"})
    private String exportFormat;
}
