package com.finance.dashboard.service.impl;

import com.finance.dashboard.dto.response.DashboardResponse;
import com.finance.dashboard.dto.response.TransactionResponse;
import com.finance.dashboard.enums.TransactionType;
import com.finance.dashboard.repository.TransactionRepository;
import com.finance.dashboard.service.DashboardService;
import com.finance.dashboard.util.Mapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Builds the dashboard summary by aggregating data from the repository.
 * All the math is done in the DB (via JPQL) to keep it fast.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final TransactionRepository transactionRepository;

    @Override
    public DashboardResponse getSummary() {
        BigDecimal totalIncome   = transactionRepository.sumByType(TransactionType.INCOME);
        BigDecimal totalExpenses = transactionRepository.sumByType(TransactionType.EXPENSE);
        BigDecimal netBalance    = totalIncome.subtract(totalExpenses);

        Map<String, BigDecimal> incomeByCategory   = buildCategoryMap(TransactionType.INCOME);
        Map<String, BigDecimal> expenseByCategory  = buildCategoryMap(TransactionType.EXPENSE);
        Map<String, Map<String, BigDecimal>> trends = buildMonthlyTrends();

        List<TransactionResponse> recent = transactionRepository
                .findTop10ByDeletedFalseOrderByCreatedAtDesc()
                .stream()
                .map(Mapper::toTransactionResponse)
                .collect(Collectors.toList());

        return DashboardResponse.builder()
                .totalIncome(totalIncome)
                .totalExpenses(totalExpenses)
                .netBalance(netBalance)
                .incomeByCategory(incomeByCategory)
                .expenseByCategory(expenseByCategory)
                .monthlyTrends(trends)
                .recentTransactions(recent)
                .build();
    }

    /**
     * Builds a { category -> total } map for a given transaction type.
     */
    private Map<String, BigDecimal> buildCategoryMap(TransactionType type) {
        List<Object[]> rows = transactionRepository.sumGroupedByCategoryAndType(type);
        Map<String, BigDecimal> map = new LinkedHashMap<>();
        for (Object[] row : rows) {
            map.put((String) row[0], (BigDecimal) row[1]);
        }
        return map;
    }

    /**
     * Builds monthly trends: { "2024-01" -> { "INCOME": X, "EXPENSE": Y } }
     * Useful for a line chart on the frontend dashboard.
     */
    private Map<String, Map<String, BigDecimal>> buildMonthlyTrends() {
        List<Object[]> rows = transactionRepository.monthlyTrends();
        Map<String, Map<String, BigDecimal>> trends = new LinkedHashMap<>();

        for (Object[] row : rows) {
            String month  = (String) row[0];
            String type   = (String) row[1];
            BigDecimal total = (BigDecimal) row[2];

            trends.computeIfAbsent(month, k -> new HashMap<>()).put(type, total);
        }
        return trends;
    }
}
