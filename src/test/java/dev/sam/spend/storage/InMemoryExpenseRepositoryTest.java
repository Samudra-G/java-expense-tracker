package dev.sam.spend.storage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import dev.sam.spend.model.Category;
import dev.sam.spend.model.Expense;

/**
 * InMemoryExpenseRepositoryTest
 */
public class InMemoryExpenseRepositoryTest {

    private static final Category VALID_CATEGORY = new Category("food");
    private static final LocalDate VALID_DATE = LocalDate.of(2026, 11, 28);
    private static final String VALID_NOTE = "Note";

    private Repository<Expense, Long> repository;

    @BeforeEach
    void setUp() {
        repository = new InMemoryExpenseRepository();
    }

    /**
     * Repository.save() method tests
     */
    @Test
    void shouldAssignIdToNewExpense() {
        Expense expense = createExpense("249.5");

        Expense saved = repository.save(expense);

        assertNotNull(saved.id());
        assertNull(expense.id());
        assertEquals(new BigDecimal("249.50"), saved.amount());
    }

    @Test
    void shouldIncrementIdForEachNewExpense() {
        Expense savedExpense1 = repository.save(createExpense("50"));
        Expense savedExpense2 = repository.save(createExpense("249.5"));

        assertNotEquals(savedExpense1.id(), savedExpense2.id());
        assertEquals(1L, savedExpense1.id());
        assertEquals(2L, savedExpense2.id());
    }

    @Test
    void shouldUpdateExistingExpense() {
        Expense savedExpense1 = repository.save(createExpense("50"));

        Expense savedExpense2 = repository.save(createExpense(savedExpense1.id(), "249.5"));

        assertEquals(savedExpense1.id(), savedExpense2.id());
        assertNotEquals(savedExpense1.amount(), savedExpense2.amount());
    }

    @Test
    void shouldRejectUpdateForNonexistentId() {
        Expense nonexistentExpense = createExpense(10L, "10.00");

        NoSuchElementException exception = assertThrows(
            NoSuchElementException.class,
            () -> repository.save(nonexistentExpense)
        );
        assertEquals("Invalid ID. No corresponding expense to update", exception.getMessage());
    }

    @Test
    void shouldNotReuseDeletedIds() {
        Expense savedExpense1 = repository.save(createExpense("10.00"));
        Long expense1Id = repository.extractID(savedExpense1);
        repository.deleteById(expense1Id);

        Expense savedExpense2 = repository.save(createExpense("100.00"));
        Long expense2Id = repository.extractID(savedExpense2);

        assertNotEquals(expense1Id, expense2Id);
    }

    @Test
    void shouldRejectNullExpense() {
        NullPointerException exception = assertThrows(
            NullPointerException.class,
            () -> repository.save(null)
        );

        assertEquals("Entity cannot be null", exception.getMessage());
    }

    /**
     * Repository.findById() method tests
     */

    @Test
    void shouldFindExpenseById() {
        Expense expense = repository.save(createExpense("100.00"));

        Optional<Expense> result = repository.findById(expense.id());

        assertTrue(result.isPresent());
        assertEquals(expense, result.orElseThrow());
    }

    @Test
    void shouldReturnEmptyForNonexistentId() {
        assertTrue(repository.findById(999L).isEmpty());
    }

    @Test
    void shouldReturnEmptyAfterExpenseDeletion() {
        Expense expense = repository.save(createExpense("100.00"));

        repository.deleteById(expense.id());

        assertTrue(repository.findById(expense.id()).isEmpty());
    }

    /**
     * Repository.findAll() method tests
     */
    @Test
    void shouldReturnAllExpenses() {
        repository.save(createExpense("100.00"));
        repository.save(createExpense("200.00"));
        repository.save(createExpense("300.00"));

        List<Expense> expenses = repository.findAll();

        assertEquals(3, expenses.size());
    }

    @Test
    void shouldReturnEmptyListWhenRepositoryIsEmpty() {
        assertTrue(repository.findAll().isEmpty());
    }

    @Test
    void shouldReturnUnmodifiableList() {
        repository.save(createExpense("100.00"));

        List<Expense> expenses = repository.findAll();

        assertThrows(
            UnsupportedOperationException.class,
            () -> expenses.clear()
        );
    }

    @Test
    void shouldReturnSnapshotRatherThanLiveCollection() {
        repository.save(createExpense("100.00"));

        List<Expense> snapshot = repository.findAll();

        repository.save(createExpense("200.00"));

        assertEquals(1, snapshot.size());
        assertEquals(2, repository.findAll().size());
    }

    /**
     * Repository.deleteById() method tests
     */

    @Test
    void shouldDeleteExistingExpense() {
        Expense expense = repository.save(createExpense("100.00"));

        assertTrue(repository.deleteById(expense.id()));
        assertTrue(repository.findById(expense.id()).isEmpty());
    }

    @Test
    void shouldReturnFalseWhenDeletingNonexistentExpense() {
        assertFalse(repository.deleteById(999L));
    }

    @Test
    void shouldReturnFalseWhenDeletingSameExpenseTwice() {
        Expense expense = repository.save(createExpense("100.00"));

        assertTrue(repository.deleteById(expense.id()));
        assertFalse(repository.deleteById(expense.id()));
    }

    /**
     * Test helpers
     */
    private static Expense createExpense(String amount) {
        return new Expense(new BigDecimal(amount), VALID_CATEGORY, VALID_NOTE, VALID_DATE);
    }

    private static Expense createExpense(Long id, String amount) {
        return new Expense(id, new BigDecimal(amount), VALID_CATEGORY, VALID_NOTE, VALID_DATE);
    }
}
