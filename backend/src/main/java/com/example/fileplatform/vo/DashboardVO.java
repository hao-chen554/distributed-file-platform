package com.example.fileplatform.vo;

import java.util.List;

public record DashboardVO(long fileCount, long taskCount, double successRate, double avgDurationSeconds,
                          List<TrendPoint> taskTrend) {
    public record TrendPoint(String date, long count) {
    }
}
