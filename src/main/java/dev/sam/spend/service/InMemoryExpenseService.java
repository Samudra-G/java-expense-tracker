package dev.sam.spend.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;
import java.util.stream.Collectors;

import dev.sam.spend.exception.ExpenseNotFoundException;
import dev.sam.spend.model.Category;
import dev.sam.spend.model.Expense;
import dev.sam.spend.storage.Repository;

/**
 * InMemoryExpenseService
 */
public class InMemoryExpenseService implements ExpenseService{

    private final Repository<Expense, Long> repository;

    public InMemoryExpenseService(Repository<Expense, Long> repository) {
        this.repository = repository;
    }

    public Expense addExpense(BigDecimal amount, Category category, String note, LocalDate date) {
        LocalDate effectiveDate = Objects.requireNonNullElse(date, LocalDate.now());
        Expense expense = new Expense(amount, category, note, effectiveDate);

        return repository.save(expense);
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

    public List<Expense> listExpenses(YearMonth month, Category category) {
        return repository.findAll().stream()
            .filter(e -> month == null || month.equals(YearMonth.from(e.date())))
            .filter(e -> category == null || category.equals(e.category()))
            .toList();
    }

    public BigDecimal getTotal(YearMonth month) {
        return repository.findAll().stream()
            .filter(e -> month == null || month.equals(YearMonth.from(e.date())))
            .map(Expense::amount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public Map<Category, BigDecimal> getSummaryByCategory(YearMonth month) {
        return repository.findAll().stream()
            .filter(e -> month == null || month.equals(YearMonth.from(e.date())))
            .collect(Collectors.groupingBy(
                Expense::category,
                TreeMap::new,
                Collectors.reducing(BigDecimal.ZERO, Expense::amount, BigDecimal::add)
            ));
    }

    public List<Expense> getTopExpenses(int limit) {
        if(limit <= 0) {
            throw new IllegalArgumentException("Limit cannot be less than one.");
        }

        return repository.findAll().stream()
            .sorted(HIGHEST_FIRST)
            .limit(limit)
            .toList();
    }

    private static final Comparator<Expense> HIGHEST_FIRST =
        Comparator.comparing(Expense::amount)
            .thenComparing(Expense::date)
            .thenComparing(Expense::id)
            .reversed();

    public Map<YearMonth, BigDecimal> getSummaryByMonth(YearMonth from, YearMonth to) {
        Objects.requireNonNull(from, "Comparison YearMonth can not be null.");
        Objects.requireNonNull(to, "Comparison YearMonth can not be null.");

        if(from.isAfter(to)) {
            throw new IllegalArgumentException("from YearMonth cannot be after to");
        }

        return repository.findAll().stream()
            .filter(expense -> {
                YearMonth month = YearMonth.from(expense.date());
                return !month.isBefore(from) && !month.isAfter(to);
            })
            .collect(Collectors.groupingBy(
                expense -> YearMonth.from(expense.date()),
                TreeMap::new,
                Collectors.reducing(BigDecimal.ZERO, Expense::amount, BigDecimal::add)
            ));
    }
}
