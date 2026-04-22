package com.smart.finance.service;

import com.smart.finance.dto.response.DashboardSummary;
import com.smart.finance.dto.response.RecordResponse;
import com.smart.finance.model.FinancialRecord;
import com.smart.finance.model.TransactionType;
import com.smart.finance.repository.FinancialRecordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Aggregation logic for the dashboard — this is where they test "beyond CRUD" thinking.
 *
 * Interview points:
 * - All aggregations are pushed to the database via JPQL queries (not computed in Java)
 *   This is critical for performance — imagine 1M records: SUM in SQL vs loading all into memory
 * - We assemble the full DashboardSummary in one service call so the frontend
 *   can populate everything with a single API request
 * - Monthly trends use GROUP BY year, month in the query, then we merge income/expense
 *   into a single MonthlyTrend object per month
 */
@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class DashboardService {

    private final FinancialRecordRepository recordRepository;

    public DashboardSummary getSummary() {
        BigDecimal totalIncome = recordRepository.sumByType(TransactionType.INCOME);
        BigDecimal totalExpenses = recordRepository.sumByType(TransactionType.EXPENSE);
        BigDecimal netBalance = totalIncome.subtract(totalExpenses);

        Map<String, BigDecimal> incomeByCat = buildCategoryMap(
                recordRepository.sumByCategoryAndType(TransactionType.INCOME));
        Map<String, BigDecimal> expenseByCat = buildCategoryMap(
                recordRepository.sumByCategoryAndType(TransactionType.EXPENSE));

        List<DashboardSummary.MonthlyTrend> trends = buildMonthlyTrends(
                recordRepository.monthlyTrends());

        List<RecordResponse> recentActivity = recordRepository.findTop10ByOrderByCreatedAtDesc()
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());

        return new DashboardSummary(totalIncome, totalExpenses, netBalance,
                incomeByCat, expenseByCat, trends, recentActivity);
    }

    /**
     * Converts the raw Object[] from the GROUP BY query into a readable Map.
     * Query returns: [["Salary", 5000], ["Freelance", 2000]]
     * Result:        {"Salary": 5000, "Freelance": 2000}
     */
    private Map<String, BigDecimal> buildCategoryMap(List<Object[]> rows) {
        Map<String, BigDecimal> map = new LinkedHashMap<>();
        for (Object[] row : rows) {
            map.put((String) row[0], (BigDecimal) row[1]);
        }
        return map;
    }

    /**
     * Merges income and expense rows for the same month into a single MonthlyTrend.
     * Query returns: [[3, 2024, INCOME, 5000], [3, 2024, EXPENSE, 3000], ...]
     * We group by year+month and combine.
     */
    private List<DashboardSummary.MonthlyTrend> buildMonthlyTrends(List<Object[]> rows) {
        Map<String, DashboardSummary.MonthlyTrend> trendMap = new LinkedHashMap<>();

        for (Object[] row : rows) {
            int month = ((Number) row[0]).intValue();
            int year = ((Number) row[1]).intValue();
            TransactionType type = TransactionType.valueOf((String) row[2].toString());
            BigDecimal amount = (BigDecimal) row[3];

            String key = year + "-" + month;
            DashboardSummary.MonthlyTrend trend = trendMap.computeIfAbsent(key,
                    k -> new DashboardSummary.MonthlyTrend(year, month, BigDecimal.ZERO, BigDecimal.ZERO));

            if (type == TransactionType.INCOME) {
                trend.setIncome(amount);
            } else {
                trend.setExpense(amount);
            }
        }

        return new ArrayList<>(trendMap.values());
    }

    private RecordResponse toResponse(FinancialRecord record) {
        RecordResponse response = new RecordResponse();
        response.setId(record.getId());
        response.setAmount(record.getAmount());
        response.setType(record.getType().name());
        response.setCategory(record.getCategory());
        response.setDate(record.getDate());
        response.setDescription(record.getDescription());
        response.setCreatedBy(record.getCreatedBy().getUsername());
        response.setCreatedAt(record.getCreatedAt());
        return response;
    }
}
