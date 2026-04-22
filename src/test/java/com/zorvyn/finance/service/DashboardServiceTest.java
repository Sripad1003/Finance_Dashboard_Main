package com.smart.finance.service;

import com.smart.finance.dto.response.DashboardSummary;
import com.smart.finance.model.FinancialRecord;
import com.smart.finance.model.Role;
import com.smart.finance.model.TransactionType;
import com.smart.finance.model.User;
import com.smart.finance.repository.FinancialRecordRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DashboardServiceTest {

    @Mock
    private FinancialRecordRepository recordRepository;

    @InjectMocks
    private DashboardService dashboardService;

    @Test
    @DisplayName("Should calculate correct summary totals")
    void getSummary_CorrectTotals() {
        when(recordRepository.sumByType(TransactionType.INCOME)).thenReturn(new BigDecimal("10000.00"));
        when(recordRepository.sumByType(TransactionType.EXPENSE)).thenReturn(new BigDecimal("4000.00"));
        when(recordRepository.sumByCategoryAndType(TransactionType.INCOME))
                .thenReturn(Arrays.asList(new Object[]{"Salary", new BigDecimal("8000.00")},
                                          new Object[]{"Freelance", new BigDecimal("2000.00")}));
        when(recordRepository.sumByCategoryAndType(TransactionType.EXPENSE))
                .thenReturn(Arrays.asList(new Object[]{"Rent", new BigDecimal("3000.00")},
                                          new Object[]{"Food", new BigDecimal("1000.00")}));
        when(recordRepository.monthlyTrends()).thenReturn(Collections.emptyList());
        when(recordRepository.findTop10ByOrderByCreatedAtDesc()).thenReturn(Collections.emptyList());

        DashboardSummary summary = dashboardService.getSummary();

        assertEquals(new BigDecimal("10000.00"), summary.getTotalIncome());
        assertEquals(new BigDecimal("4000.00"), summary.getTotalExpenses());
        assertEquals(new BigDecimal("6000.00"), summary.getNetBalance());
        assertEquals(2, summary.getIncomeByCat().size());
        assertEquals(2, summary.getExpenseByCat().size());
        assertEquals(new BigDecimal("8000.00"), summary.getIncomeByCat().get("Salary"));
    }

    @Test
    @DisplayName("Should handle zero records gracefully")
    void getSummary_EmptyData() {
        when(recordRepository.sumByType(TransactionType.INCOME)).thenReturn(BigDecimal.ZERO);
        when(recordRepository.sumByType(TransactionType.EXPENSE)).thenReturn(BigDecimal.ZERO);
        when(recordRepository.sumByCategoryAndType(TransactionType.INCOME)).thenReturn(Collections.emptyList());
        when(recordRepository.sumByCategoryAndType(TransactionType.EXPENSE)).thenReturn(Collections.emptyList());
        when(recordRepository.monthlyTrends()).thenReturn(Collections.emptyList());
        when(recordRepository.findTop10ByOrderByCreatedAtDesc()).thenReturn(Collections.emptyList());

        DashboardSummary summary = dashboardService.getSummary();

        assertEquals(BigDecimal.ZERO, summary.getTotalIncome());
        assertEquals(BigDecimal.ZERO, summary.getNetBalance());
        assertTrue(summary.getIncomeByCat().isEmpty());
        assertTrue(summary.getRecentActivity().isEmpty());
    }

    @Test
    @DisplayName("Should merge monthly trends correctly")
    void getSummary_MonthlyTrends() {
        List<Object[]> trendRows = Arrays.asList(
                new Object[]{1, 2024, TransactionType.INCOME, new BigDecimal("5000.00")},
                new Object[]{1, 2024, TransactionType.EXPENSE, new BigDecimal("3000.00")},
                new Object[]{2, 2024, TransactionType.INCOME, new BigDecimal("5500.00")}
        );

        when(recordRepository.sumByType(TransactionType.INCOME)).thenReturn(BigDecimal.ZERO);
        when(recordRepository.sumByType(TransactionType.EXPENSE)).thenReturn(BigDecimal.ZERO);
        when(recordRepository.sumByCategoryAndType(TransactionType.INCOME)).thenReturn(Collections.emptyList());
        when(recordRepository.sumByCategoryAndType(TransactionType.EXPENSE)).thenReturn(Collections.emptyList());
        when(recordRepository.monthlyTrends()).thenReturn(trendRows);
        when(recordRepository.findTop10ByOrderByCreatedAtDesc()).thenReturn(Collections.emptyList());

        DashboardSummary summary = dashboardService.getSummary();

        assertEquals(2, summary.getMonthlyTrends().size());
        // January should have both income and expense
        DashboardSummary.MonthlyTrend jan = summary.getMonthlyTrends().get(0);
        assertEquals(1, jan.getMonth());
        assertEquals(new BigDecimal("5000.00"), jan.getIncome());
        assertEquals(new BigDecimal("3000.00"), jan.getExpense());
        // February should have income only, expense defaults to ZERO
        DashboardSummary.MonthlyTrend feb = summary.getMonthlyTrends().get(1);
        assertEquals(2, feb.getMonth());
        assertEquals(new BigDecimal("5500.00"), feb.getIncome());
        assertEquals(BigDecimal.ZERO, feb.getExpense());
    }
}
