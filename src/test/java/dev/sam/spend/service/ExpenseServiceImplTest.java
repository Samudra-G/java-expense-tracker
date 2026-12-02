package dev.sam.spend.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import dev.sam.spend.exception.ExpenseNotFoundException;
import dev.sam.spend.model.Category;
import dev.sam.spend.model.Expense;
import dev.sam.spend.storage.InMemoryExpenseRepository;
import dev.sam.spend.storage.Repository;

/**
 * ExpenseServiceImplTest
 */
public class ExpenseServiceImplTest {

    private static final Category VALID_CATEGORY = new Category("food");
    private static final LocalDate VALID_DATE = LocalDate.of(2026, 11, 28);
    private static final String VALID_NOTE = "Note";

    private Repository<Expense, Long> repository;
    private ExpenseService service;

    @BeforeEach
    void setUp() {
        repository = new InMemoryExpenseRepository();
        service = new ExpenseServiceImpl(repository);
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
