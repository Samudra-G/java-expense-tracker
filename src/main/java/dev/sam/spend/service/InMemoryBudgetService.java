package dev.sam.spend.service;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.Objects;

import dev.sam.spend.exception.BudgetNotFoundException;
import dev.sam.spend.model.Budget;
import dev.sam.spend.model.BudgetStatus;
import dev.sam.spend.model.Category;
import dev.sam.spend.storage.Repository;

/**
 * InMemoryBudgetService
 */
public class InMemoryBudgetService implements BudgetService {

	private final Repository<Budget, Category> budgetRepository;
	private final ExpenseService expenseService;

	public InMemoryBudgetService(
	    Repository<Budget, Category> budgetRepository,
		ExpenseService expenseService
	) {
	    this.budgetRepository = budgetRepository;
		this.expenseService = expenseService;
	}

	public Budget setBudget(Category category, BigDecimal limit) {
	    Budget budget = new Budget(category, limit);
		return budgetRepository.save(budget);
	}

	public Budget getBudget(Category category) {
	    return budgetRepository.findById(category)
					.orElseThrow(() -> new BudgetNotFoundException("No budget found with category: " + category));
	}

	public boolean deleteBudget(Category category) {
	    return budgetRepository.deleteById(category);
	}

	public BudgetStatus getBudgetStatus(Category category, YearMonth month) {
        Objects.requireNonNull(category, "Category cannot be null");
	    Objects.requireNonNull(month, "Month cannot be null");

		Budget budget = getBudget(category);
		BigDecimal budgetLimit = budget.limit();

		BigDecimal totalSpent = expenseService.getSummaryByCategory(month)
		        .getOrDefault(category, BigDecimal.ZERO);

		BigDecimal remaining = budgetLimit.subtract(totalSpent);
		boolean exceeded = totalSpent.compareTo(budgetLimit) > 0;

		return new BudgetStatus(category, month, budgetLimit, totalSpent, remaining, exceeded);
	}
}
