package dev.sam.spend.storage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.NoSuchElementException;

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

    private Repository<Expense, Long> repository;

    @BeforeEach
    void setUp() {
        repository = new InMemoryExpenseRepository();
    }

	@Test
	void shouldAssignIdToNewExpense() {
        Expense expense = new Expense(
            new BigDecimal("249.5"),
            VALID_CATEGORY,
            "  Lunch  ",
            VALID_DATE
        );

        Expense saved = repository.save(expense);

        assertNotNull(saved.id());
        assertNull(expense.id());
        assertEquals(new BigDecimal("249.50"), saved.amount());
	}

	@Test
	void shouldIncrementIdForEachNewExpense() {
        Expense expense1 = new Expense(
            new BigDecimal("50"),
            VALID_CATEGORY,
            "  Lunch  ",
            VALID_DATE
        );

        Expense savedExpense1 = repository.save(expense1);

        Expense expense2 = new Expense(
            new BigDecimal("249.5"),
            VALID_CATEGORY,
            "  Wagyu  ",
            VALID_DATE
        );
        Expense savedExpense2 = repository.save(expense2);

        assertNotEquals(savedExpense1.id(), savedExpense2.id());
        assertEquals(1L, savedExpense1.id());
        assertEquals(2L, savedExpense2.id());
	}

	@Test
	void shouldUpdateExistingExpense() {
        Expense expense1 = new Expense(
            new BigDecimal("50"),
            VALID_CATEGORY,
            "  Lunch  ",
            VALID_DATE
        );

        Expense savedExpense1 = repository.save(expense1);

        Long id = savedExpense1.getId();
        Expense expense2 = new Expense(
            id,
            new BigDecimal("249.5"),
            VALID_CATEGORY,
            "  Wagyu  ",
            VALID_DATE
        );
        Expense savedExpense2 = repository.save(expense2);

        assertEquals(savedExpense1.id(), savedExpense2.id());
        assertNotEquals(savedExpense1.amount(), savedExpense2.amount());
	}

	@Test
	void shouldRejectUpdateForNonexistentId() {
    	Expense nonexistentExpense = new Expense(
            10L,
            new BigDecimal("10.00"),
            VALID_CATEGORY,
            "Note",
            VALID_DATE
        );

       	NoSuchElementException exception = assertThrows(
            NoSuchElementException.class,
            () -> repository.save(nonexistentExpense)
        );
        assertEquals("Invalid ID. No corresponding expense to update", exception.getMessage());
	}

	@Test
	void shouldNotReuseDeletedIds() {
        Expense expense1 = new Expense(
            new BigDecimal("10.00"),
            VALID_CATEGORY,
            "Note",
            VALID_DATE
        );

        Expense savedExpense1 = repository.save(expense1);
        Long expense1Id = repository.extractID(savedExpense1);
        repository.deleteById(expense1Id);

        Expense expense2 = new Expense(
            new BigDecimal("100.00"),
            VALID_CATEGORY,
            "Note",
            VALID_DATE
        );

        Expense savedExpense2 = repository.save(expense2);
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
}
