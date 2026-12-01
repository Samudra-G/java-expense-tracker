package dev.sam.spend.storage;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;

import dev.sam.spend.model.Expense;

/**
 * InMemoryExpenseRepository
 */
public class InMemoryExpenseRepository implements Repository<Expense, Long> {

	private final Map<Long, Expense> expenses = new HashMap<>();
	private long nextId = 1L;

	@Override
	public Expense save(Expense expense) {
	    Long id = extractID(expense);

		if(id == null) {
		    id = nextId;
			Expense savedExpense = new Expense(
			    id,
				expense.amount(),
				expense.category(),
				expense.note(),
				expense.date()
			);
			expenses.put(id, savedExpense);
			nextId++;
			return savedExpense;
		}
		if(!expenses.containsKey(id))
		    throw new NoSuchElementException("Invalid ID. No corresponding expense to update");

		expenses.put(id, expense);
		return expense;
	}

	@Override
	public Optional<Expense> findById(Long id) {
		return Optional.ofNullable(expenses.get(id));
	}

	@Override
	public List<Expense> findAll() {
	    return List.copyOf(expenses.values());
	}

	@Override
	public boolean deleteById(Long id) {
	    return expenses.remove(id) != null;
	}
}
