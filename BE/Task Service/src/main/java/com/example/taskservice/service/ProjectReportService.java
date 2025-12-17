package com.example.taskservice.service;

import com.example.taskservice.model.dto.ProjectReportRequest;
import com.example.taskservice.model.dto.ProjectReportResponse;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

public interface ProjectReportService {
    /**
     * Generate a project report with the given parameters
     * @param projectId The ID of the project to generate the report for
     * @param request The report request containing filters and options
     * @return Project report data
     */
    ProjectReportResponse generateReport(Long projectId, ProjectReportRequest request);
    
    /**
     * Export a project report in the specified format
     * @param projectId The ID of the project to export
     * @param request The export request containing format and filters
     * @param response The HTTP response to write the exported file to
     * @throws IOException If an I/O error occurs during export
     */
    void exportReport(Long projectId, ProjectReportRequest request, HttpServletResponse response) throws IOException;
    
    /**
     * Generate a preview of the project report
     * @param projectId The ID of the project to preview
     * @param request The report request containing filters
     * @return Project report preview data
     */
    ProjectReportResponse previewReport(Long projectId, ProjectReportRequest request);
}
