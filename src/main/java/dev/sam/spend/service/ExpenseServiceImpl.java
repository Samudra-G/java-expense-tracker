package dev.sam.spend.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

import dev.sam.spend.exception.ExpenseNotFoundException;
import dev.sam.spend.model.Category;
import dev.sam.spend.model.Expense;
import dev.sam.spend.storage.Repository;

/**
 * ExpenseServiceImpl
 */
public class ExpenseServiceImpl implements ExpenseService{

    private final Repository<Expense, Long> repository;

    public ExpenseServiceImpl(Repository<Expense, Long> repository) {
        this.repository = repository;
    }

    public Expense addExpense(BigDecimal amount, Category category, String note, LocalDate date) {
        LocalDate effectiveDate = Objects.requireNonNullElse(date, LocalDate.now());
        Expense expense = new Expense(amount, category, note, effectiveDate);

        return repository.save(expense);
    }

    public Expense addExpense(BigDecimal amount, Category category, String note) {
        return addExpense(amount, category, note, null);
    }

    public Expense getExpense(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ExpenseNotFoundException("No expense found with id: " + id));
    }

    public Expense updateExpense(Long id, BigDecimal amount, Category category, String note, LocalDate date) {
        Expense existing = getExpense(id);

        Expense updated = new Expense(
            existing.id(),
            amount != null ? amount : existing.amount(),
            category != null ? category : existing.category(),
            note != null ? note : existing.note(),
            date != null ? date : existing.date()
        );

        return repository.save(updated);
    }

    public Expense deleteExpense(Long id) {
        Expense existing = getExpense(id);
        repository.deleteById(existing.id());
        return existing;
    }
}
