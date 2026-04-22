package com.smart.finance.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * Aggregated dashboard data — returned as a single response so the frontend
 * can populate the entire dashboard with one API call instead of multiple.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DashboardSummary {
    private BigDecimal totalIncome;
    private BigDecimal totalExpenses;
    private BigDecimal netBalance;
    private Map<String, BigDecimal> incomeByCat;   // category -> total
    private Map<String, BigDecimal> expenseByCat;  // category -> total
    private List<MonthlyTrend> monthlyTrends;
    private List<RecordResponse> recentActivity;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MonthlyTrend {
        private int year;
        private int month;
        private BigDecimal income;
        private BigDecimal expense;
    }
}
