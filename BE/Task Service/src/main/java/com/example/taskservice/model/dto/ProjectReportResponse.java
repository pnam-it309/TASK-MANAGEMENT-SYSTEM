package com.example.taskservice.model.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Response object containing project report data")
public class ProjectReportResponse {
    @Schema(description = "ID of the project")
    private Long projectId;
    
    @Schema(description = "Name of the project")
    private String projectName;
    
    @Schema(description = "Start date of the report period")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate startDate;
    
    @Schema(description = "End date of the report period")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate endDate;
    
    @Schema(description = "Type of the generated report")
    private String reportType;
    
    @Schema(description = "Summary statistics of the project")
    private ProjectSummary summary;
    
    @Schema(description = "Task distribution by status")
    private Map<String, Long> tasksByStatus;
    
    @Schema(description = "Task distribution by priority")
    private Map<String, Long> tasksByPriority;
    
    @Schema(description = "Task distribution by assignee")
    private Map<String, Long> tasksByAssignee;
    
    @Schema(description = "List of tasks included in the report")
    private List<TaskInfo> tasks;
    
    @Schema(description = "Base64 encoded report content (for direct download)")
    private String fileContent;
    
    @Schema(description = "MIME type of the exported file")
    private String contentType;
    
    @Schema(description = "Suggested filename for the exported report")
    private String filename;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Project summary statistics")
    public static class ProjectSummary {
        @Schema(description = "Total number of tasks")
        private int totalTasks;
        
        @Schema(description = "Number of completed tasks")
        private int completedTasks;
        
        @Schema(description = "Number of in-progress tasks")
        private int inProgressTasks;
        
        @Schema(description = "Number of overdue tasks")
        private int overdueTasks;
        
        @Schema(description = "Project completion percentage (0-100)")
        private double completionPercentage;
        
        @Schema(description = "Average time to complete tasks in days")
        private double averageCompletionTimeDays;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Task information for the report")
    public static class TaskInfo {
        @Schema(description = "Task ID")
        private Long id;
        
        @Schema(description = "Task title")
        private String title;
        
        @Schema(description = "Task status")
        private String status;
        
        @Schema(description = "Task priority")
        private String priority;
        
        @Schema(description = "Name of the assignee")
        private String assignee;
        
        @Schema(description = "Due date of the task")
        @JsonFormat(pattern = "yyyy-MM-dd")
        private LocalDate dueDate;
        
        @Schema(description = "Completion percentage of the task (0-100)")
        private double progress;
    }
}
