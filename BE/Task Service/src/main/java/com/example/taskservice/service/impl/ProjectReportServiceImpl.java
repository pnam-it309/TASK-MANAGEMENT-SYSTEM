package com.example.taskservice.service.impl;

import com.example.taskservice.model.dto.ProjectReportRequest;
import com.example.taskservice.model.dto.ProjectReportResponse;
import com.example.taskservice.model.entity.ProjectEntity;
import com.example.taskservice.model.entity.TaskEntity;
import com.example.taskservice.model.entity.Status;
import com.example.taskservice.repository.ProjectRepository;
import com.example.taskservice.repository.TaskRepository;
import com.example.taskservice.service.ProjectReportService;
import com.lowagie.text.*;
import com.lowagie.text.Font;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;

import java.awt.Color;
import java.io.IOException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProjectReportServiceImpl implements ProjectReportService {

    private final ProjectRepository projectRepository;
    private final TaskRepository taskRepository;

    @Override
    public ProjectReportResponse generateReport(Long projectId, ProjectReportRequest request) {
        ProjectEntity project = projectRepository.findById(projectId)
                .orElseThrow(() -> new RuntimeException("Project not found"));

        LocalDate startDate = request.getStartDate() != null ? request.getStartDate() : LocalDate.now().minusMonths(1);
        LocalDate endDate = request.getEndDate() != null ? request.getEndDate() : LocalDate.now();

        List<TaskEntity> tasks = taskRepository.findByProjectIdAndCreatedAtBetween(
                projectId,
                com.example.taskservice.util.DateUtil.toOffsetDateTime(startDate),
                com.example.taskservice.util.DateUtil.toOffsetDateTime(endDate.plusDays(1))
        );

        return buildReportResponse(project, tasks, startDate, endDate, request.getReportType());
    }

    @Override
    public void exportReport(Long projectId, ProjectReportRequest request, HttpServletResponse response) throws IOException {
        ProjectReportResponse report = generateReport(projectId, request);
        String filename = String.format("project_%d_report_%s_%s.%s", 
                projectId, 
                request.getStartDate(), 
                request.getEndDate(), 
                request.getExportFormat().toLowerCase());

        switch (request.getExportFormat().toUpperCase()) {
            case "PDF" -> exportToPdf(report, response, filename);
            case "EXCEL" -> exportToExcel(report, response, filename);
            default -> throw new IllegalArgumentException("Unsupported export format: " + request.getExportFormat());
        }
    }

    @Override
    public ProjectReportResponse previewReport(Long projectId, ProjectReportRequest request) {
        return generateReport(projectId, request);
    }

    private ProjectReportResponse buildReportResponse(ProjectEntity project, List<TaskEntity> tasks, 
                                                    LocalDate startDate, LocalDate endDate, String reportType) {
        Map<Status, Long> tasksByStatus = tasks.stream()
                .collect(Collectors.groupingBy(TaskEntity::getStatus, Collectors.counting()));

        return ProjectReportResponse.builder()
                .projectId(project.getId())
                .projectName(project.getName())
                .startDate(startDate)
                .endDate(endDate)
                .reportType(reportType)
                .summary(createProjectSummary(tasks, tasksByStatus))
                .tasksByStatus(convertEnumMapToString(tasksByStatus))
                .tasksByPriority(calculateTasksByPriority(tasks))
                .tasksByAssignee(calculateTasksByAssignee(tasks))
                .tasks(mapToTaskInfoList(tasks))
                .build();
    }

    private ProjectReportResponse.ProjectSummary createProjectSummary(List<TaskEntity> tasks, 
                                                                    Map<Status, Long> tasksByStatus) {
        long totalTasks = tasks.size();
        long completedTasks = tasksByStatus.getOrDefault(Status.DONE, 0L);
        long inProgressTasks = tasksByStatus.getOrDefault(Status.IN_PROGRESS, 0L) +
                              tasksByStatus.getOrDefault(Status.REVIEW, 0L);
        long overdueTasks = tasks.stream()
                .filter(t -> t.getDueDate() != null && 
                           t.getDueDate().isBefore(LocalDate.now()) && 
                           t.getStatus() != Status.DONE)
                .count();

        double completionPercentage = totalTasks > 0 ? (completedTasks * 100.0) / totalTasks : 0;
        double avgCompletionTime = calculateAverageCompletionTime(tasks);

        return ProjectReportResponse.ProjectSummary.builder()
                .totalTasks((int) totalTasks)
                .completedTasks((int) completedTasks)
                .inProgressTasks((int) inProgressTasks)
                .overdueTasks((int) overdueTasks)
                .completionPercentage(Math.round(completionPercentage * 100.0) / 100.0)
                .averageCompletionTimeDays(avgCompletionTime)
                .build();
    }

    private double calculateAverageCompletionTime(List<TaskEntity> tasks) {
        return tasks.stream()
                .filter(t -> t.getStartDate() != null && t.getEndDate() != null)
                .mapToLong(t -> java.time.temporal.ChronoUnit.DAYS.between(
                        t.getStartDate(), 
                        t.getEndDate()))
                .average()
                .orElse(0.0);
    }

    private Map<String, Long> convertEnumMapToString(Map<Status, Long> enumMap) {
        return enumMap.entrySet().stream()
                .collect(Collectors.toMap(
                        e -> e.getKey().name(),
                        Map.Entry::getValue
                ));
    }

    private Map<String, Long> calculateTasksByPriority(List<TaskEntity> tasks) {
        return tasks.stream()
                .collect(Collectors.groupingBy(
                        t -> t.getPriority().name(),
                        Collectors.counting()
                ));
    }

    private Map<String, Long> calculateTasksByAssignee(List<TaskEntity> tasks) {
        return tasks.stream()
                .filter(t -> t.getAssigneeId() != null)
                .collect(Collectors.groupingBy(
                        t -> "User " + t.getAssigneeId(), // In a real app, fetch user names
                        Collectors.counting()
                ));
    }

    private List<ProjectReportResponse.TaskInfo> mapToTaskInfoList(List<TaskEntity> tasks) {
        return tasks.stream()
                .map(task -> ProjectReportResponse.TaskInfo.builder()
                        .id(task.getId())
                        .title(task.getTitle())
                        .status(task.getStatus().name())
                        .priority(task.getPriority().name())
                        .assignee("User " + task.getAssigneeId()) // In a real app, fetch user name
                        .dueDate(task.getDueDate())
                        .progress(task.getProgress() != null ? 
                                task.getProgress().doubleValue() : 0.0)
                        .build())
                .collect(Collectors.toList());
    }

    private void exportToPdf(ProjectReportResponse report, HttpServletResponse response, String filename) 
            throws IOException {
        response.setContentType("application/pdf");
        response.setHeader(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + filename);

        Document document = new Document(PageSize.A4);
        try {
            PdfWriter.getInstance(document, response.getOutputStream());
            document.open();

            // Title
            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, Color.DARK_GRAY);
            Paragraph title = new Paragraph("Project Report: " + report.getProjectName(), titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            title.setSpacingAfter(20);
            document.add(title);

            // Report Period
            Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12);
            Paragraph period = new Paragraph(
                    String.format("Period: %s to %s", 
                            report.getStartDate(), 
                            report.getEndDate()),
                    headerFont);
            period.setSpacingAfter(10);
            document.add(period);

            // Summary Section
            addSectionTitle(document, "Summary");
            addSummaryTable(document, report.getSummary());

            // Task Distribution
            addSectionTitle(document, "Task Distribution");
            addDistributionTables(document, report);

            // Task List
            addSectionTitle(document, "Task List");
            addTaskTable(document, report.getTasks());

        } catch (DocumentException e) {
            throw new IOException("Error generating PDF", e);
        } finally {
            document.close();
        }
    }

    private void addSectionTitle(Document document, String title) throws DocumentException {
        Font sectionFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14, Color.BLUE);
        Paragraph sectionTitle = new Paragraph(title, sectionFont);
        sectionTitle.setSpacingBefore(20);
        sectionTitle.setSpacingAfter(10);
        document.add(sectionTitle);
    }

    private void addSummaryTable(Document document, ProjectReportResponse.ProjectSummary summary) 
            throws DocumentException {
        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(100);
        table.setSpacingBefore(10);
        table.setSpacingAfter(10);

        addTableHeaderCell(table, "Metric");
        addTableHeaderCell(table, "Value");

        addTableRow(table, "Total Tasks", String.valueOf(summary.getTotalTasks()));
        addTableRow(table, "Completed Tasks", String.valueOf(summary.getCompletedTasks()));
        addTableRow(table, "In Progress Tasks", String.valueOf(summary.getInProgressTasks()));
        addTableRow(table, "Overdue Tasks", String.valueOf(summary.getOverdueTasks()));
        addTableRow(table, "Completion %", String.format("%.2f%%", summary.getCompletionPercentage()));
        addTableRow(table, "Avg. Completion Time (days)", String.format("%.1f", summary.getAverageCompletionTimeDays()));

        document.add(table);
    }

    private void addDistributionTables(Document document, ProjectReportResponse report) 
            throws DocumentException {
        // Status Distribution
        Paragraph statusTitle = new Paragraph("By Status:", 
                FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12));
        document.add(statusTitle);
        addKeyValueTable(document, report.getTasksByStatus());

        // Priority Distribution
        Paragraph priorityTitle = new Paragraph("By Priority:", 
                FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12));
        priorityTitle.setSpacingBefore(10);
        document.add(priorityTitle);
        addKeyValueTable(document, report.getTasksByPriority());

        // Assignee Distribution
        if (!report.getTasksByAssignee().isEmpty()) {
            Paragraph assigneeTitle = new Paragraph("By Assignee:", 
                    FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12));
            assigneeTitle.setSpacingBefore(10);
            document.add(assigneeTitle);
            addKeyValueTable(document, report.getTasksByAssignee());
        }
    }

    private void addKeyValueTable(Document document, Map<String, Long> data) 
            throws DocumentException {
        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(50);
        table.setHorizontalAlignment(Element.ALIGN_LEFT);
        
        for (Map.Entry<String, Long> entry : data.entrySet()) {
            addTableRow(table, entry.getKey(), entry.getValue().toString());
        }
        
        document.add(table);
    }

    private void addTaskTable(Document document, List<ProjectReportResponse.TaskInfo> tasks) 
            throws DocumentException {
        if (tasks.isEmpty()) {
            document.add(new Paragraph("No tasks found."));
            return;
        }

        PdfPTable table = new PdfPTable(5);
        table.setWidthPercentage(100);
        table.setWidths(new float[]{1, 3, 2, 2, 2});
        table.setSpacingBefore(10);

        // Table headers
        addTableHeaderCell(table, "ID");
        addTableHeaderCell(table, "Title");
        addTableHeaderCell(table, "Status");
        addTableHeaderCell(table, "Assignee");
        addTableHeaderCell(table, "Progress");

        // Table rows
        for (ProjectReportResponse.TaskInfo task : tasks) {
            table.addCell(task.getId().toString());
            table.addCell(task.getTitle());
            table.addCell(task.getStatus());
            table.addCell(task.getAssignee());
            table.addCell(String.format("%.0f%%", task.getProgress()));
        }

        document.add(table);
    }

    private void addTableHeaderCell(PdfPTable table, String text) {
        PdfPCell cell = new PdfPCell(new Phrase(text));
        cell.setBackgroundColor(new Color(200, 200, 200));
        cell.setPadding(5);
        table.addCell(cell);
    }

    private void addTableRow(PdfPTable table, String label, String value) {
        table.addCell(new Phrase(label, FontFactory.getFont(FontFactory.HELVETICA)));
        table.addCell(new Phrase(value, FontFactory.getFont(FontFactory.HELVETICA)));
    }

    private void exportToExcel(ProjectReportResponse report, HttpServletResponse response, String filename) 
            throws IOException {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + filename);

        try (Workbook workbook = new XSSFWorkbook()) {
            // Summary Sheet
            createSummarySheet(workbook, report);
            
            // Tasks Sheet
            createTasksSheet(workbook, report.getTasks());
            
            // Write the workbook to the response
            workbook.write(response.getOutputStream());
        }
    }

    private void createSummarySheet(Workbook workbook, ProjectReportResponse report) {
        Sheet sheet = workbook.createSheet("Summary");
        int rowNum = 0;
        
        // Project Info
        Row headerRow = sheet.createRow(rowNum++);
        headerRow.createCell(0).setCellValue("Project Report: " + report.getProjectName());
        
        // Report Period
        rowNum++;
        Row periodRow = sheet.createRow(rowNum++);
        periodRow.createCell(0).setCellValue("Period:");
        periodRow.createCell(1).setCellValue(
                String.format("%s to %s", report.getStartDate(), report.getEndDate()));
        
        // Summary Table
        rowNum++;
        Row summaryHeader = sheet.createRow(rowNum++);
        summaryHeader.createCell(0).setCellValue("Metric");
        summaryHeader.createCell(1).setCellValue("Value");
        
        ProjectReportResponse.ProjectSummary summary = report.getSummary();
        addExcelRow(sheet, rowNum++, "Total Tasks", summary.getTotalTasks());
        addExcelRow(sheet, rowNum++, "Completed Tasks", summary.getCompletedTasks());
        addExcelRow(sheet, rowNum++, "In Progress Tasks", summary.getInProgressTasks());
        addExcelRow(sheet, rowNum++, "Overdue Tasks", summary.getOverdueTasks());
        addExcelRow(sheet, rowNum++, "Completion %", summary.getCompletionPercentage());
        addExcelRow(sheet, rowNum++, "Avg. Completion Time (days)", summary.getAverageCompletionTimeDays());
        
        // Auto-size columns
        for (int i = 0; i < 2; i++) {
            sheet.autoSizeColumn(i);
        }
    }
    
    private void addExcelRow(Sheet sheet, int rowNum, String label, Object value) {
        Row row = sheet.createRow(rowNum);
        row.createCell(0).setCellValue(label);
        
        if (value instanceof Number) {
            if (value instanceof Double || value instanceof Float) {
                row.createCell(1).setCellValue(((Number) value).doubleValue());
            } else {
                row.createCell(1).setCellValue(((Number) value).intValue());
            }
        } else {
            row.createCell(1).setCellValue(String.valueOf(value));
        }
    }
    
    private void createTasksSheet(Workbook workbook, List<ProjectReportResponse.TaskInfo> tasks) {
        if (tasks.isEmpty()) return;
        
        Sheet sheet = workbook.createSheet("Tasks");
        int rowNum = 0;
        
        // Table header
        Row headerRow = sheet.createRow(rowNum++);
        String[] headers = {"ID", "Title", "Status", "Priority", "Assignee", "Due Date", "Progress %"};
        for (int i = 0; i < headers.length; i++) {
            headerRow.createCell(i).setCellValue(headers[i]);
        }
        
        // Table rows
        for (ProjectReportResponse.TaskInfo task : tasks) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(task.getId());
            row.createCell(1).setCellValue(task.getTitle());
            row.createCell(2).setCellValue(task.getStatus());
            row.createCell(3).setCellValue(task.getPriority());
            row.createCell(4).setCellValue(task.getAssignee());
            
            if (task.getDueDate() != null) {
                row.createCell(5).setCellValue(task.getDueDate().toString());
            }
            
            row.createCell(6).setCellValue(task.getProgress());
        }
        
        // Auto-size columns
        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
        }
    }
}
