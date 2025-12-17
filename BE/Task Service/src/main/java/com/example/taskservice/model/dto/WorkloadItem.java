package com.example.taskservice.model.dto;

public class WorkloadItem {
    private Long assigneeId;
    private long total;
    private long inProgress;
    private long overdue;

    public WorkloadItem() {}
    public WorkloadItem(Long assigneeId, long total, long inProgress, long overdue) {
        this.assigneeId = assigneeId;
        this.total = total;
        this.inProgress = inProgress;
        this.overdue = overdue;
    }

    public Long getAssigneeId() { return assigneeId; }
    public void setAssigneeId(Long assigneeId) { this.assigneeId = assigneeId; }
    public long getTotal() { return total; }
    public void setTotal(long total) { this.total = total; }
    public long getInProgress() { return inProgress; }
    public void setInProgress(long inProgress) { this.inProgress = inProgress; }
    public long getOverdue() { return overdue; }
    public void setOverdue(long overdue) { this.overdue = overdue; }
}
