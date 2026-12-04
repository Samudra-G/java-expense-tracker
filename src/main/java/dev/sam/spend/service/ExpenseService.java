package dev.sam.spend.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;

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
    List<Expense> listExpenses(YearMonth month, Category category);
    default List<Expense> listExpenses() {
        return listExpenses(null, null);
    }
    default List<Expense> listExpenses(YearMonth month) {
        return listExpenses(month, null);
    }
    default List<Expense> listExpenses(Category category) {
        return listExpenses(null, category);
    }
    BigDecimal getTotal(YearMonth month);
    default BigDecimal getTotal() {
        return getTotal(null);
    }
    Map<Category, BigDecimal> getSummaryByCategory(YearMonth month);
    default Map<Category, BigDecimal> getSummaryByCategory() {
        return getSummaryByCategory(null);
    }
    List<Expense> getTopExpenses(int limit);
    Map<YearMonth, BigDecimal> getSummaryByMonth(YearMonth from, YearMonth to);
}
