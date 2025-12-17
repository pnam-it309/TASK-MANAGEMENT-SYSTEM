package com.example.taskservice.controller;

import com.example.taskservice.model.dto.ProjectReportRequest;
import com.example.taskservice.model.dto.ProjectReportResponse;
import com.example.taskservice.service.ProjectReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;

@RestController
@RequestMapping("/api/projects/{projectId}/reports")
@RequiredArgsConstructor
@Tag(name = "Project Reports", description = "APIs for generating and exporting project reports")
public class ProjectReportController {

    private final ProjectReportService reportService;

    @PostMapping("/generate")
    @Operation(summary = "Generate a project report")
    public ResponseEntity<ProjectReportResponse> generateReport(
            @Parameter(description = "ID of the project", required = true)
            @PathVariable Long projectId,
            
            @Parameter(description = "Report generation criteria")
            @Valid @RequestBody ProjectReportRequest request) {
        
        ProjectReportResponse report = reportService.generateReport(projectId, request);
        return ResponseEntity.ok(report);
    }

    @PostMapping("/preview")
    @Operation(summary = "Preview a project report")
    public ResponseEntity<ProjectReportResponse> previewReport(
            @Parameter(description = "ID of the project", required = true)
            @PathVariable Long projectId,
            
            @Parameter(description = "Report preview criteria")
            @Valid @RequestBody ProjectReportRequest request) {
        
        ProjectReportResponse preview = reportService.previewReport(projectId, request);
        return ResponseEntity.ok(preview);
    }

    @PostMapping("/export")
    @Operation(summary = "Export a project report")
    public void exportReport(
            @Parameter(description = "ID of the project", required = true)
            @PathVariable Long projectId,
            
            @Parameter(description = "Export criteria")
            @Valid @RequestBody ProjectReportRequest request,
            
            HttpServletResponse response) throws IOException {
        
        reportService.exportReport(projectId, request, response);
    }

    @GetMapping("/export/quick")
    @Operation(summary = "Quick export a project report with query parameters")
    public void quickExportReport(
            @Parameter(description = "ID of the project", required = true)
            @PathVariable Long projectId,
            
            @Parameter(description = "Start date (yyyy-MM-dd)")
            @RequestParam(required = false) String startDate,
            
            @Parameter(description = "End date (yyyy-MM-dd)")
            @RequestParam(required = false) String endDate,
            
            @Parameter(description = "Type of report", 
                      example = "SUMMARY", 
                      schema = @Schema(allowableValues = {"SUMMARY", "TASKS_BY_STATUS", "TASKS_BY_PRIORITY", "TASKS_BY_ASSIGNEE"}))
            @RequestParam(defaultValue = "SUMMARY") String reportType,
            
            @Parameter(description = "Export format", 
                      example = "PDF", 
                      schema = @Schema(allowableValues = {"PDF", "EXCEL"}))
            @RequestParam(defaultValue = "PDF") String format,
            
            HttpServletResponse response) throws IOException {
        
        ProjectReportRequest request = new ProjectReportRequest();
        request.setStartDate(startDate != null ? java.time.LocalDate.parse(startDate) : null);
        request.setEndDate(endDate != null ? java.time.LocalDate.parse(endDate) : null);
        request.setReportType(reportType);
        request.setExportFormat(format);
        
        reportService.exportReport(projectId, request, response);
    }
}
