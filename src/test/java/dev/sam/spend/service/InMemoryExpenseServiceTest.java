package dev.sam.spend.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import dev.sam.spend.exception.ExpenseNotFoundException;
import dev.sam.spend.model.Category;
import dev.sam.spend.model.Expense;
import dev.sam.spend.storage.InMemoryExpenseRepository;
import dev.sam.spend.storage.Repository;

/**
 * InMemoryExpenseServiceTest
 */
public class InMemoryExpenseServiceTest {

    private static final Category VALID_CATEGORY = new Category("food");
    private static final LocalDate VALID_DATE = LocalDate.of(2026, 11, 28);
    private static final String VALID_NOTE = "Note";

    private Repository<Expense, Long> repository;
    private ExpenseService service;

    @BeforeEach
    void setUp() {
        repository = new InMemoryExpenseRepository();
        service = new InMemoryExpenseService(repository);
    }

    /**
     * addExpense() tests
     */
    @Test
    void shouldAddExpenseSuccessfully() {
        Expense expense = addExpense("450", VALID_CATEGORY, VALID_NOTE, VALID_DATE);

        assertEquals(new BigDecimal("450.00"), expense.amount());
        assertEquals(VALID_CATEGORY, expense.category());
        assertEquals(VALID_NOTE, expense.note());
        assertEquals(VALID_DATE, expense.date());
    }

    @Test
    void shouldDefaultDateToToday() {
        Expense expense = addExpense("450", VALID_CATEGORY, VALID_NOTE);

        assertEquals(LocalDate.now(), expense.date());
    }

    @Test
    void shouldAllowNullNote() {
        Expense expense = addExpense("450", VALID_CATEGORY, null);

        assertEquals("", expense.note());
    }

    @Test
    void shouldRejectZeroAmount() {
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> addExpense("0", VALID_CATEGORY, VALID_NOTE, VALID_DATE));

        assertEquals("Amount must be positive.", exception.getMessage());
    }

    @Test
    void shouldRejectNegativeAmount() {
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> addExpense("-1", VALID_CATEGORY, VALID_NOTE, VALID_DATE));

        assertEquals("Amount must be positive.", exception.getMessage());
    }

    @Test
    void shouldRejectNullCategory() {
        NullPointerException exception = assertThrows(
            NullPointerException.class,
            () -> addExpense("500", null, VALID_NOTE, VALID_DATE));

        assertEquals("Category cannot be null", exception.getMessage());
    }

    /**
     * getExpense() tests
     */

    @Test
    void shouldRetrieveExistingExpense() {
        Expense expense = addExpense("40", VALID_CATEGORY, VALID_NOTE, VALID_DATE);

        Expense existing = service.getExpense(expense.id());

        assertEquals(expense.id(), existing.id());
        assertEquals(expense.amount(), existing.amount());
        assertEquals(expense.note(), existing.note());
        assertEquals(expense.date(), existing.date());
    }

    @Test
    void shouldThrowWhenExpenseDoesNotExist() {
        ExpenseNotFoundException exception = assertThrows(
            ExpenseNotFoundException.class,
            () -> service.getExpense(8L));

        assertEquals("No expense found with id: " + 8L, exception.getMessage());
    }

    @Test
    void shouldRejectNullId() {
        ExpenseNotFoundException exception = assertThrows(
            ExpenseNotFoundException.class,
            () -> service.getExpense(null));

        assertEquals("No expense found with id: " + null, exception.getMessage());
    }

    /**
     * updateExpense() tests
     */
    @Test
    void shouldUpdateAmount() {
        Expense original = addExpense("450", VALID_CATEGORY, VALID_NOTE, VALID_DATE);
        BigDecimal newAmount = new BigDecimal("600.00");

        Expense updated = service.updateExpense(original.id(), newAmount, null, null, null);

        assertEquals(newAmount, updated.amount());
        assertEquals(original.category(), updated.category());
        assertEquals(original.note(), updated.note());
        assertEquals(original.date(), updated.date());
    }

    @Test
    void shouldUpdateCategory() {
        Expense original = addExpense("450", VALID_CATEGORY, VALID_NOTE, VALID_DATE);
        Category newCategory = new Category("travel");

        Expense updated = service.updateExpense(original.id(), null, newCategory, null, null);

        assertEquals(newCategory, updated.category());
        assertEquals(original.amount(), updated.amount());
        assertEquals(original.note(), updated.note());
        assertEquals(original.date(), updated.date());
    }

    @Test
    void shouldUpdateNote() {
        Expense original = addExpense("450", VALID_CATEGORY, VALID_NOTE, VALID_DATE);

        Expense updated = service.updateExpense(original.id(), null, null, "New note", null);

        assertEquals("New note", updated.note());
        assertEquals(original.amount(), updated.amount());
        assertEquals(original.category(), updated.category());
        assertEquals(original.date(), updated.date());
    }

    @Test
    void shouldUpdateDate() {
        Expense original = addExpense("450", VALID_CATEGORY, VALID_NOTE, VALID_DATE);
        LocalDate newDate = LocalDate.of(2026, 12, 1);

        Expense updated = service.updateExpense(original.id(), null, null, null, newDate);

        assertEquals(newDate, updated.date());
        assertEquals(original.amount(), updated.amount());
        assertEquals(original.category(), updated.category());
        assertEquals(original.note(), updated.note());
    }

    @Test
    void shouldUpdateMultipleFields() {
        Expense original = addExpense("450", VALID_CATEGORY, VALID_NOTE, VALID_DATE);
        BigDecimal newAmount = new BigDecimal("75.50");
        Category newCategory = new Category("travel");

        Expense updated = service.updateExpense(original.id(), newAmount, newCategory, null, null);

        assertEquals(newAmount, updated.amount());
        assertEquals(newCategory, updated.category());
        assertEquals(original.note(), updated.note());
        assertEquals(original.date(), updated.date());
    }

    @Test
    void shouldPreserveUnspecifiedFields() {
        Expense original = addExpense("450", VALID_CATEGORY, VALID_NOTE, VALID_DATE);

        Expense updated = service.updateExpense(original.id(), null, null, null, null);

        assertEquals(original, updated);
    }

    @Test
    void shouldPreserveOriginalExpense() {
        Expense original = addExpense("450", VALID_CATEGORY, VALID_NOTE, VALID_DATE);

        service.updateExpense(
            original.id(),
            new BigDecimal("999.00"),
            new Category("travel"),
            "Changed",
            LocalDate.of(2026, 1, 1));

        assertEquals(new BigDecimal("450.00"), original.amount());
        assertEquals(VALID_CATEGORY, original.category());
        assertEquals(VALID_NOTE, original.note());
        assertEquals(VALID_DATE, original.date());
    }

    @Test
    void shouldThrowWhenUpdatingNonexistentExpense() {
        ExpenseNotFoundException exception = assertThrows(
            ExpenseNotFoundException.class,
            () -> service.updateExpense(8L, new BigDecimal("10.00"), null, null, null));

        assertEquals("No expense found with id: " + 8L, exception.getMessage());
    }

    @Test
    void shouldRejectNonPositiveAmountOnUpdate() {
        Expense original = addExpense("450", VALID_CATEGORY, VALID_NOTE, VALID_DATE);

        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> service.updateExpense(original.id(), new BigDecimal("-5"), null, null, null));

        assertEquals("Amount must be positive.", exception.getMessage());
    }

    /**
     * deleteExpense() tests
     */
    @Test
    void shouldDeleteExistingExpense() {
        Expense expense = addExpense("450", VALID_CATEGORY, VALID_NOTE, VALID_DATE);

        Expense deleted = service.deleteExpense(expense.id());

        assertEquals(expense, deleted);
    }

    @Test
    void shouldRemoveExpenseFromRepository() {
        Expense expense = addExpense("450", VALID_CATEGORY, VALID_NOTE, VALID_DATE);

        service.deleteExpense(expense.id());

        ExpenseNotFoundException exception = assertThrows(
            ExpenseNotFoundException.class,
            () -> service.getExpense(expense.id()));

        assertEquals("No expense found with id: " + expense.id(), exception.getMessage());
    }

    @Test
    void shouldThrowWhenDeletingNonexistentExpense() {
        ExpenseNotFoundException exception = assertThrows(
            ExpenseNotFoundException.class,
            () -> service.deleteExpense(8L));

        assertEquals("No expense found with id: " + 8L, exception.getMessage());
    }

    @Test
    void shouldNotAllowDeletingSameExpenseTwice() {
        Expense expense = addExpense("450", VALID_CATEGORY, VALID_NOTE, VALID_DATE);
        service.deleteExpense(expense.id());

        ExpenseNotFoundException exception = assertThrows(
            ExpenseNotFoundException.class,
            () -> service.deleteExpense(expense.id()));

        assertEquals("No expense found with id: " + expense.id(), exception.getMessage());
    }

    /**
     * listExpenses() tests
     */
    @Test
    void shouldReturnEmptyListWhenNoExpensesExist() {
        assertEquals(List.of(), service.listExpenses());
    }

    @Test
    void shouldReturnAllExpensesWhenNoFiltersGiven() {
        Expense e1 = addExpense("10", new Category("food"), VALID_NOTE, LocalDate.of(2026, 11, 5));
        Expense e2 = addExpense("20", new Category("travel"), VALID_NOTE, LocalDate.of(2026, 12, 1));
        Expense e3 = addExpense("30", new Category("rent"), VALID_NOTE, LocalDate.of(2025, 3, 9));

        assertSameExpenses(List.of(e1, e2, e3), service.listExpenses());
        assertSameExpenses(List.of(e1, e2, e3), service.listExpenses(null, null));
    }

    @Test
    void shouldFilterByMonth() {
        Expense nov1 = addExpense("10", new Category("food"), VALID_NOTE, LocalDate.of(2026, 11, 5));
        Expense nov2 = addExpense("20", new Category("travel"), VALID_NOTE, LocalDate.of(2026, 11, 20));
        addExpense("30", new Category("food"), VALID_NOTE, LocalDate.of(2026, 12, 1));

        List<Expense> result = service.listExpenses(YearMonth.of(2026, 11));

        assertSameExpenses(List.of(nov1, nov2), result);
    }

    @Test
    void shouldFilterByCategory() {
        Expense food1 = addExpense("10", new Category("food"), VALID_NOTE, LocalDate.of(2026, 11, 5));
        Expense food2 = addExpense("20", new Category("food"), VALID_NOTE, LocalDate.of(2026, 12, 1));
        addExpense("30", new Category("travel"), VALID_NOTE, LocalDate.of(2026, 11, 5));

        List<Expense> result = service.listExpenses(new Category("food"));

        assertSameExpenses(List.of(food1, food2), result);
    }

    @Test
    void shouldFilterByMonthAndCategory() {
        Expense match = addExpense("10", new Category("food"), VALID_NOTE, LocalDate.of(2026, 11, 5));
        addExpense("20", new Category("food"), VALID_NOTE, LocalDate.of(2026, 12, 1));   // wrong month
        addExpense("30", new Category("travel"), VALID_NOTE, LocalDate.of(2026, 11, 5)); // wrong category
        addExpense("40", new Category("travel"), VALID_NOTE, LocalDate.of(2026, 12, 1)); // both wrong

        List<Expense> result = service.listExpenses(YearMonth.of(2026, 11), new Category("food"));

        assertSameExpenses(List.of(match), result);
    }

    @Test
    void shouldReturnEmptyListWhenNothingMatchesFilters() {
        addExpense("10", new Category("food"), VALID_NOTE, LocalDate.of(2026, 11, 5));

        assertEquals(List.of(), service.listExpenses(YearMonth.of(2024, 1)));
        assertEquals(List.of(), service.listExpenses(new Category("travel")));
        assertEquals(List.of(), service.listExpenses(YearMonth.of(2026, 11), new Category("travel")));
    }

    @Test
    void shouldNotMatchSameMonthInDifferentYear() {
        Expense thisYear = addExpense("10", VALID_CATEGORY, VALID_NOTE, LocalDate.of(2026, 11, 15));
        addExpense("20", VALID_CATEGORY, VALID_NOTE, LocalDate.of(2025, 11, 15));

        List<Expense> result = service.listExpenses(YearMonth.of(2026, 11));

        assertSameExpenses(List.of(thisYear), result);
    }

    @Test
    void shouldIncludeFirstAndLastDayOfMonth() {
        Expense first = addExpense("10", VALID_CATEGORY, VALID_NOTE, LocalDate.of(2026, 11, 1));
        Expense last = addExpense("20", VALID_CATEGORY, VALID_NOTE, LocalDate.of(2026, 11, 30));
        addExpense("30", VALID_CATEGORY, VALID_NOTE, LocalDate.of(2026, 10, 31));
        addExpense("40", VALID_CATEGORY, VALID_NOTE, LocalDate.of(2026, 12, 1));

        List<Expense> result = service.listExpenses(YearMonth.of(2026, 11));

        assertSameExpenses(List.of(first, last), result);
    }

    @Test
    void shouldNotListDeletedExpenses() {
        Expense kept = addExpense("10", VALID_CATEGORY, VALID_NOTE, VALID_DATE);
        Expense removed = addExpense("20", VALID_CATEGORY, VALID_NOTE, VALID_DATE);

        service.deleteExpense(removed.id());

        assertSameExpenses(List.of(kept), service.listExpenses());
    }

    /**
     * getTotal() tests
     */
    @Test
    void shouldGetTotalAcrossAllExpenses() {
        addExpense("20", VALID_CATEGORY, VALID_NOTE, LocalDate.of(2026, 11, 30));
        addExpense("30", VALID_CATEGORY, VALID_NOTE, LocalDate.of(2026, 10, 31));
        addExpense("40", VALID_CATEGORY, VALID_NOTE, LocalDate.of(2026, 12, 1));

        BigDecimal totalExpense = service.getTotal();
        assertEquals(new BigDecimal("90.00"), totalExpense);
    }

    @Test
    void shouldGetTotalAcrossSpecifiedMonth() {
        addExpense("20", VALID_CATEGORY, VALID_NOTE, LocalDate.of(2026, 11, 30));
        addExpense("30", VALID_CATEGORY, VALID_NOTE, LocalDate.of(2026, 10, 31));
        addExpense("50", VALID_CATEGORY, VALID_NOTE, LocalDate.of(2026, 10, 5));
        addExpense("70", VALID_CATEGORY, VALID_NOTE, LocalDate.of(2026, 10, 21));
        addExpense("40", VALID_CATEGORY, VALID_NOTE, LocalDate.of(2026, 12, 1));

        BigDecimal totalExpense = service.getTotal(YearMonth.of(2026, 10));
        assertEquals(new BigDecimal("150.00"), totalExpense);
    }

    @Test
    void shouldGetZeroForEmptyRepository() {
        assertEquals(BigDecimal.ZERO, service.getTotal());
    }

    @Test
    void shouldGetZeroForNoMatch() {
        addExpense("20", VALID_CATEGORY, VALID_NOTE, LocalDate.of(2026, 11, 30));
        addExpense("30", VALID_CATEGORY, VALID_NOTE, LocalDate.of(2026, 10, 31));

        assertEquals(BigDecimal.ZERO, service.getTotal(YearMonth.of(2026, 9)));
    }

    @Test
    void shouldNotLoseDecimalPrecision() {
        addExpense("0.5", VALID_CATEGORY, VALID_NOTE, LocalDate.of(2026, 10, 5));
        addExpense("0.01", VALID_CATEGORY, VALID_NOTE, LocalDate.of(2026, 10, 21));
        addExpense("40", VALID_CATEGORY, VALID_NOTE, LocalDate.of(2026, 12, 1));

        assertEquals(new BigDecimal("40.51"), service.getTotal());
        assertEquals(new BigDecimal("0.51"), service.getTotal(YearMonth.of(2026, 10)));
    }

    /**
     * getSummaryByCategory() tests
     */
    @Test
    void shouldGroupExpensesByCategory() {
        addExpense("10", new Category("food"), VALID_NOTE, VALID_DATE);
        addExpense("20", new Category("travel"), VALID_NOTE, VALID_DATE);
        addExpense("30", new Category("food"), VALID_NOTE, VALID_DATE);

        Map<Category, BigDecimal> summary = service.getSummaryByCategory(null);

        assertEquals(Set.of(new Category("food"), new Category("travel")), summary.keySet());
    }

    @Test
    void shouldSumAmountsWithinEachCategory() {
        addExpense("10.25", new Category("food"), VALID_NOTE, VALID_DATE);
        addExpense("30.50", new Category("food"), VALID_NOTE, VALID_DATE);
        addExpense("20", new Category("travel"), VALID_NOTE, VALID_DATE);

        Map<Category, BigDecimal> summary = service.getSummaryByCategory(null);

        assertEquals(
            Map.of(
                new Category("food"), new BigDecimal("40.75"),
                new Category("travel"), new BigDecimal("20.00")),
            summary);
    }

    @Test
    void shouldFilterSummaryByMonth() {
        addExpense("10", new Category("food"), VALID_NOTE, LocalDate.of(2026, 11, 1));
        addExpense("20", new Category("food"), VALID_NOTE, LocalDate.of(2026, 11, 30));
        addExpense("30", new Category("food"), VALID_NOTE, LocalDate.of(2026, 12, 1));
        addExpense("40", new Category("food"), VALID_NOTE, LocalDate.of(2025, 11, 15));
        addExpense("50", new Category("travel"), VALID_NOTE, LocalDate.of(2026, 10, 31));

        Map<Category, BigDecimal> summary = service.getSummaryByCategory(YearMonth.of(2026, 11));

        assertEquals(Map.of(new Category("food"), new BigDecimal("30.00")), summary);
    }

    @Test
    void shouldReturnEmptyMapWhenNoExpensesMatch() {
        assertEquals(Map.of(), service.getSummaryByCategory(null));

        addExpense("10", VALID_CATEGORY, VALID_NOTE, LocalDate.of(2026, 11, 5));

        assertEquals(Map.of(), service.getSummaryByCategory(YearMonth.of(2026, 9)));
    }

    @Test
    void shouldTreatCategoryNamesCaseInsensitively() {
        assertEquals(new Category("food"), new Category("Food"));

        addExpense("10", new Category("Food"), VALID_NOTE, VALID_DATE);
        addExpense("20", new Category("food"), VALID_NOTE, VALID_DATE);

        Map<Category, BigDecimal> summary = service.getSummaryByCategory(null);

        assertEquals(1, summary.size());
        assertEquals(new BigDecimal("30.00"), summary.get(new Category("FOOD")));
    }

    @Test
    void shouldReturnCategoriesInAlphabeticalOrder() {
        addExpense("10", new Category("travel"), VALID_NOTE, VALID_DATE);
        addExpense("20", new Category("food"), VALID_NOTE, VALID_DATE);
        addExpense("30", new Category("rent"), VALID_NOTE, VALID_DATE);

        Map<Category, BigDecimal> summary = service.getSummaryByCategory(null);

        assertEquals(
            List.of(new Category("food"), new Category("rent"), new Category("travel")),
            List.copyOf(summary.keySet()));
    }

    /**
     * getTopExpenses() tests
     */
    @Test
    void shouldReturnHighestExpensesFirst() {
        Expense medium = addExpense("50", VALID_CATEGORY, VALID_NOTE, VALID_DATE);
        Expense large = addExpense("100", VALID_CATEGORY, VALID_NOTE, VALID_DATE);
        Expense small = addExpense("9", VALID_CATEGORY, VALID_NOTE, VALID_DATE);

        assertEquals(List.of(large, medium, small), service.getTopExpenses(3));
    }

    @Test
    void shouldRespectRequestedLimit() {
        addExpense("10", VALID_CATEGORY, VALID_NOTE, VALID_DATE);
        Expense largest = addExpense("40", VALID_CATEGORY, VALID_NOTE, VALID_DATE);
        addExpense("20", VALID_CATEGORY, VALID_NOTE, VALID_DATE);
        Expense secondLargest = addExpense("30", VALID_CATEGORY, VALID_NOTE, VALID_DATE);

        assertEquals(List.of(largest, secondLargest), service.getTopExpenses(2));
    }

    @Test
    void shouldReturnAllTopExpensesWhenFewerThanLimit() {
        Expense small = addExpense("10", VALID_CATEGORY, VALID_NOTE, VALID_DATE);
        Expense large = addExpense("20", VALID_CATEGORY, VALID_NOTE, VALID_DATE);

        assertEquals(List.of(large, small), service.getTopExpenses(10));
    }

    @Test
    void shouldRejectZeroLimit() {
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> service.getTopExpenses(0));

        assertEquals("Limit cannot be less than one.", exception.getMessage());
    }

    @Test
    void shouldRejectNegativeLimit() {
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> service.getTopExpenses(-1));

        assertEquals("Limit cannot be less than one.", exception.getMessage());
    }

    @Test
    void shouldBreakAmountTiesUsingDateThenId() {
        Expense newerDate = addExpense("50", VALID_CATEGORY, VALID_NOTE, LocalDate.of(2026, 11, 20));
        Expense olderLowerId = addExpense("50", VALID_CATEGORY, VALID_NOTE, LocalDate.of(2026, 11, 10));
        Expense olderHigherId = addExpense("50", VALID_CATEGORY, VALID_NOTE, LocalDate.of(2026, 11, 10));

        assertEquals(
            List.of(newerDate, olderHigherId, olderLowerId),
            service.getTopExpenses(3));
    }

    @Test
    void shouldReturnUnmodifiableList() {
        Expense expense = addExpense("10", VALID_CATEGORY, VALID_NOTE, VALID_DATE);

        List<Expense> result = service.getTopExpenses(1);

        assertThrows(UnsupportedOperationException.class, () -> result.add(expense));
        assertThrows(UnsupportedOperationException.class, () -> result.remove(0));
    }

    /**
     * getSummaryByMonth() tests
     */
    @Test
    void shouldSumAmountsWithinEachMonth() {
        addExpense("10.25", VALID_CATEGORY, VALID_NOTE, LocalDate.of(2026, 10, 5));
        addExpense("30.50", new Category("travel"), VALID_NOTE, LocalDate.of(2026, 10, 21));
        addExpense("20", VALID_CATEGORY, VALID_NOTE, LocalDate.of(2026, 11, 5));

        Map<YearMonth, BigDecimal> summary =
            service.getSummaryByMonth(YearMonth.of(2026, 10), YearMonth.of(2026, 11));

        assertEquals(
            Map.of(
                YearMonth.of(2026, 10), new BigDecimal("40.75"),
                YearMonth.of(2026, 11), new BigDecimal("20.00")),
            summary);
    }

    @Test
    void shouldIncludeBoundaryDaysAndExcludeOutsideRange() {
        addExpense("10", VALID_CATEGORY, VALID_NOTE, LocalDate.of(2026, 9, 30));
        addExpense("20", VALID_CATEGORY, VALID_NOTE, LocalDate.of(2026, 10, 1));
        addExpense("30", VALID_CATEGORY, VALID_NOTE, LocalDate.of(2026, 11, 30));
        addExpense("40", VALID_CATEGORY, VALID_NOTE, LocalDate.of(2026, 12, 1));

        Map<YearMonth, BigDecimal> summary =
            service.getSummaryByMonth(YearMonth.of(2026, 10), YearMonth.of(2026, 11));

        assertEquals(
            Map.of(
                YearMonth.of(2026, 10), new BigDecimal("20.00"),
                YearMonth.of(2026, 11), new BigDecimal("30.00")),
            summary);
    }

    @Test
    void shouldSummarizeSingleMonthWhenFromEqualsTo() {
        addExpense("10", VALID_CATEGORY, VALID_NOTE, LocalDate.of(2026, 11, 5));
        addExpense("20", VALID_CATEGORY, VALID_NOTE, LocalDate.of(2026, 12, 1));

        Map<YearMonth, BigDecimal> summary =
            service.getSummaryByMonth(YearMonth.of(2026, 11), YearMonth.of(2026, 11));

        assertEquals(Map.of(YearMonth.of(2026, 11), new BigDecimal("10.00")), summary);
    }

    @Test
    void shouldReturnMonthsInChronologicalOrderAcrossYears() {
        addExpense("10", VALID_CATEGORY, VALID_NOTE, LocalDate.of(2026, 1, 5));
        addExpense("20", VALID_CATEGORY, VALID_NOTE, LocalDate.of(2025, 11, 5));
        addExpense("30", VALID_CATEGORY, VALID_NOTE, LocalDate.of(2025, 12, 5));

        Map<YearMonth, BigDecimal> summary =
            service.getSummaryByMonth(YearMonth.of(2025, 11), YearMonth.of(2026, 1));

        assertEquals(
            List.of(YearMonth.of(2025, 11), YearMonth.of(2025, 12), YearMonth.of(2026, 1)),
            List.copyOf(summary.keySet()));
    }

    @Test
    void shouldOmitMonthsWithoutExpenses() {
        addExpense("10", VALID_CATEGORY, VALID_NOTE, LocalDate.of(2026, 9, 5));
        addExpense("20", VALID_CATEGORY, VALID_NOTE, LocalDate.of(2026, 11, 5));

        Map<YearMonth, BigDecimal> summary =
            service.getSummaryByMonth(YearMonth.of(2026, 9), YearMonth.of(2026, 11));

        assertEquals(
            Set.of(YearMonth.of(2026, 9), YearMonth.of(2026, 11)),
            summary.keySet());
    }

    @Test
    void shouldReturnEmptyMonthSummaryWhenNothingInRange() {
        YearMonth month = YearMonth.of(2026, 9);
        assertEquals(Map.of(), service.getSummaryByMonth(month, month));

        addExpense("10", VALID_CATEGORY, VALID_NOTE, VALID_DATE);

        assertEquals(Map.of(), service.getSummaryByMonth(month, month));
    }

    @Test
    void shouldRejectNullFromMonth() {
        NullPointerException exception = assertThrows(
            NullPointerException.class,
            () -> service.getSummaryByMonth(null, YearMonth.of(2026, 11)));

        assertEquals("Comparison YearMonth can not be null.", exception.getMessage());
    }

    @Test
    void shouldRejectNullToMonth() {
        NullPointerException exception = assertThrows(
            NullPointerException.class,
            () -> service.getSummaryByMonth(YearMonth.of(2026, 11), null));

        assertEquals("Comparison YearMonth can not be null.", exception.getMessage());
    }

    @Test
    void shouldRejectFromMonthAfterToMonth() {
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> service.getSummaryByMonth(YearMonth.of(2026, 12), YearMonth.of(2026, 11)));

        assertEquals("from YearMonth cannot be after to", exception.getMessage());
    }

    /**
     * Compares ignoring order, since findAll() order depends on the backing map.
     */
    private void assertSameExpenses(List<Expense> expected, List<Expense> actual) {
        assertEquals(expected.size(), actual.size());
        assertEquals(Set.copyOf(expected), Set.copyOf(actual));
    }

    /**
     * Test helpers
     */
    private Expense addExpense(String amount, Category category, String note, LocalDate date) {
        return service.addExpense(
            new BigDecimal(amount),
            category,
            note,
            date
        );
    }

    private Expense addExpense(String amount, Category category, String note) {
        return service.addExpense(new BigDecimal(amount), category, note);
    }
}
