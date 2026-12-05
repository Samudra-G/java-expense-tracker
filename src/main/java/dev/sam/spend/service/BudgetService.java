package dev.sam.spend.service;

import java.math.BigDecimal;
import java.time.YearMonth;

import dev.sam.spend.model.Budget;
import dev.sam.spend.model.BudgetStatus;
import dev.sam.spend.model.Category;

/**
 * BudgetService
 */
public interface BudgetService {

	Budget setBudget(Category category, BigDecimal limit);
	Budget getBudget(Category category);
	boolean deleteBudget(Category category);
	BudgetStatus getBudgetStatus(Category category, YearMonth month);
}
