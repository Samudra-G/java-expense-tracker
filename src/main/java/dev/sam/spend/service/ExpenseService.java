package dev.sam.spend.service;

import java.math.BigDecimal;
import java.time.LocalDate;

import dev.sam.spend.model.Category;
import dev.sam.spend.model.Expense;

/**
 * ExpenseService
 */
public interface ExpenseService {
    Expense addExpense(BigDecimal amount, Category category, String note, LocalDate date);
    default Expense addExpense(BigDecimal amount, Category category, String note) {
        return addExpense(amount, category, note, null);
    }
    Expense getExpense(Long id);
    Expense updateExpense(Long id, BigDecimal amount, Category category, String note, LocalDate date);
    Expense deleteExpense(Long id);
}
