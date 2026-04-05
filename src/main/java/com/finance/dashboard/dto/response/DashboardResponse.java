package com.finance.dashboard.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardResponse {

    private BigDecimal totalIncome;
    private BigDecimal totalExpenses;
    private BigDecimal netBalance;

    // e.g. { "Salary": 50000, "Freelance": 10000 }
    private Map<String, BigDecimal> incomeByCategory;
    private Map<String, BigDecimal> expenseByCategory;

    // e.g. { "2024-01": { "INCOME": 50000, "EXPENSE": 30000 } }
    private Map<String, Map<String, BigDecimal>> monthlyTrends;

    private List<TransactionResponse> recentTransactions;
}
