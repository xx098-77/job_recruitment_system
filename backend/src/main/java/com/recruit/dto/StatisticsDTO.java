package com.recruit.dto;

public class StatisticsDTO {
    private long totalPositions;
    private long publishedCount;
    private long closedCount;
    private long pendingCount;
    private long draftCount;
    private double avgActiveDays;

    public long getTotalPositions() { return totalPositions; }
    public void setTotalPositions(long totalPositions) { this.totalPositions = totalPositions; }

    public long getPublishedCount() { return publishedCount; }
    public void setPublishedCount(long publishedCount) { this.publishedCount = publishedCount; }

    public long getClosedCount() { return closedCount; }
    public void setClosedCount(long closedCount) { this.closedCount = closedCount; }

    public long getPendingCount() { return pendingCount; }
    public void setPendingCount(long pendingCount) { this.pendingCount = pendingCount; }

    public long getDraftCount() { return draftCount; }
    public void setDraftCount(long draftCount) { this.draftCount = draftCount; }

    public double getAvgActiveDays() { return avgActiveDays; }
    public void setAvgActiveDays(double avgActiveDays) { this.avgActiveDays = avgActiveDays; }
}