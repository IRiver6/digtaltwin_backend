package com.packaging.twin.model.vo;

import lombok.Data;

@Data
public class TodayDashboardVO {
    private long totalLineOutput;
    private double totalPlanCompletion;
    private double totalOee;
    private double totalQualityRate;
    private int pendingAlarmCount;
    private long goodCount;
    private long badCount;
    private long pendingQualityCount;
    private long todayPlanOutput;
    private long todayActualOutput;
    private long todayRemainingOutput;
}
