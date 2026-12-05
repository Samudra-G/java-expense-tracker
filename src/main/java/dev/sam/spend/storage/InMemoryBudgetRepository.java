package dev.sam.spend.storage;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import dev.sam.spend.model.Budget;
import dev.sam.spend.model.Category;

/**
 * InMemoryBudgetRepository
 */
public class InMemoryBudgetRepository implements Repository<Budget, Category>{

	private final Map<Category, Budget> categoryBudget = new HashMap<>();

	@Override
	public Budget save(Budget budget) {
	    Objects.requireNonNull(budget, "Budget cannot be null");

		Category category = budget.category();
		categoryBudget.put(category, budget);

		return budget;
	}

	@Override
	public Optional<Budget> findById(Category category) {
	    return Optional.ofNullable(categoryBudget.get(category));
	}

	@Override
	public List<Budget> findAll() {
	    return List.copyOf(categoryBudget.values());
	}

	@Override
	public boolean deleteById(Category category) {
	    return categoryBudget.remove(category) != null;
	}
}
