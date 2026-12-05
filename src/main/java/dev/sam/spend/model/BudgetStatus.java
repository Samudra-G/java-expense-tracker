package dev.sam.spend.model;

import java.math.BigDecimal;
import java.time.YearMonth;

/**
 * BudgetStatus
 */
public record BudgetStatus(
    Category category,
    YearMonth month,
    BigDecimal budgetLimit,
    BigDecimal totalSpent,
    BigDecimal remaining,
    boolean exceeded) {}
