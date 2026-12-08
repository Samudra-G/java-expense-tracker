package dev.sam.spend.storage;

import java.util.HashSet;
import java.util.List;

import dev.sam.spend.model.Budget;
import dev.sam.spend.model.Category;
import dev.sam.spend.model.Expense;

/**
 * AppState
 */
public record AppState(
    long nextExpenseId,
    List<Expense> expenses,
    List<Budget> budgets
) {
    public AppState {
        expenses = List.copyOf(expenses);
        budgets = List.copyOf(budgets);

        if(nextExpenseId <= 0) {
            throw new IllegalArgumentException("nextExpenseId must be positive");
        }

        var ids = new HashSet<Long>();
        for(Expense expense : expenses) {
            Long id = expense.id();
            if(id == null || id >= nextExpenseId || !ids.add(id)) {
                throw new IllegalArgumentException("Invalid expense ID: " + id);
            }
        }

        var categories = new HashSet<Category>();
        for (Budget budget : budgets) {
            if (!categories.add(budget.category())) {
                throw new IllegalArgumentException("Duplicate budget: " + budget.category());
            }
        }
    }

    public static AppState empty() {
        return new AppState(1, List.of(), List.of());
    }
}
