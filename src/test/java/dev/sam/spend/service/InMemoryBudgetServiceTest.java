package dev.sam.spend.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import dev.sam.spend.exception.BudgetNotFoundException;
import dev.sam.spend.model.Budget;
import dev.sam.spend.model.BudgetStatus;
import dev.sam.spend.model.Category;
import dev.sam.spend.storage.InMemoryBudgetRepository;
import dev.sam.spend.storage.Repository;

/**
 * InMemoryBudgetServiceTest
 */
@ExtendWith(MockitoExtension.class)
public class InMemoryBudgetServiceTest {

    private static final YearMonth MONTH = YearMonth.of(2026, 12);
    private static final Category VALID_CATEGORY = new Category("food");
    private static final BigDecimal VALID_LIMIT = new BigDecimal("7000");

    private Repository<Budget, Category> repository;
    private BudgetService service;

    @Mock
    private ExpenseService expenseService;

    @BeforeEach
    void setUp() {
        repository = new InMemoryBudgetRepository();
        service = new InMemoryBudgetService(repository, expenseService);
    }

    /**
     * setBudget() tests
     */
    @Test
    void shouldAddNewBudget() {
        Budget saved = service.setBudget(VALID_CATEGORY, VALID_LIMIT);

        assertEquals(new Category("Food"), saved.category());
        assertEquals(new BigDecimal("7000.00"), saved.limit());
    }

    @Test
    void shouldUpdateExistingBudget() {
        Budget saved = service.setBudget(VALID_CATEGORY, VALID_LIMIT);
        Budget updated = service.setBudget(VALID_CATEGORY, new BigDecimal("3500.00"));

        assertEquals(saved.category(), updated.category());
        assertEquals(new BigDecimal("3500.00"), updated.limit());
        assertNotEquals(saved.limit(), updated.limit());
    }

    @Test
    void shouldRejectInvalidLimitAmount() {
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> service.setBudget(VALID_CATEGORY, new BigDecimal("-1.00"))
        );

        assertEquals("Budget limit must be positive", exception.getMessage());
    }

    @Test
    void shouldRejectNullCategory() {
        NullPointerException exception = assertThrows(
            NullPointerException.class,
            () -> service.setBudget(null, VALID_LIMIT)
        );

        assertEquals("Category cannot be null", exception.getMessage());
    }

    /**
     * getBudget() tests
     */
    @Test
    void shouldGetExistingBudget() {
        Budget saved = service.setBudget(VALID_CATEGORY, VALID_LIMIT);
        Budget budget = service.getBudget(VALID_CATEGORY);

        assertEquals(saved, budget);
        assertEquals(saved.category(), budget.category());
        assertEquals(saved.limit(), budget.limit());
    }

    @Test
    void shouldThrowWhenNoExistingBudget() {
        BudgetNotFoundException exception = assertThrows(
            BudgetNotFoundException.class,
            () -> service.getBudget(VALID_CATEGORY)
        );

        assertEquals("No budget found with category: " + VALID_CATEGORY, exception.getMessage());
    }

    @Test
    void shouldBeCaseInsensitive() {
        Budget saved = service.setBudget(VALID_CATEGORY, VALID_LIMIT);
        Budget budget = service.getBudget(new Category("FoOD"));

        assertEquals(saved, budget);
        assertEquals(saved.category(), budget.category());
    }

    /**
     * deleteBudget() tests
     */
    @Test
    void shouldDeleteExistingBudget() {
        service.setBudget(VALID_CATEGORY, VALID_LIMIT);
        assertTrue(service.deleteBudget(VALID_CATEGORY));
        assertFalse(service.deleteBudget(VALID_CATEGORY));
    }

    @Test
    void shouldNotDeleteNonExistingBudget() {
        Budget saved = service.setBudget(VALID_CATEGORY, VALID_LIMIT);
        assertFalse(service.deleteBudget(new Category("Travel")));
        assertEquals(saved, service.getBudget(VALID_CATEGORY));
        assertNotEquals(saved.category(), new Category("Travel"));
    }

    /**
     * getBudgetStatus() tests
     */
    @Test
    void shouldReturnStatusWhenUnderBudget() {
        assertStatus(Map.of(VALID_CATEGORY, new BigDecimal("2500.00")),
            "2500.00", "4500.00", false);
    }

    @Test
    void shouldNotBeExceededWhenSpentEqualsLimit() {
        assertStatus(Map.of(VALID_CATEGORY, new BigDecimal("7000.00")),
            "7000.00", "0.00", false);
    }

    @Test
    void shouldBeExceededWhenOverBudget() {
        assertStatus(Map.of(VALID_CATEGORY, new BigDecimal("7000.01")),
            "7000.01", "-0.01", true);
    }

    @Test
    void shouldTreatMissingCategoryAsZeroSpent() {
        service.setBudget(VALID_CATEGORY, VALID_LIMIT);
        when(expenseService.getSummaryByCategory(MONTH))
            .thenReturn(Map.of(new Category("Travel"), new BigDecimal("900.00")));

        BudgetStatus expected = new BudgetStatus(VALID_CATEGORY, MONTH,
            new BigDecimal("7000.00"), BigDecimal.ZERO, new BigDecimal("7000.00"), false);

        assertEquals(expected, service.getBudgetStatus(VALID_CATEGORY, MONTH));
    }

    @Test
    void shouldThrowStatusWhenNoBudget() {
        assertThrows(
            BudgetNotFoundException.class,
            () -> service.getBudgetStatus(VALID_CATEGORY, MONTH)
        );
    }

    private void assertStatus(Map<Category, BigDecimal> summary,
                              String spent, String remaining, boolean exceeded) {
        service.setBudget(VALID_CATEGORY, VALID_LIMIT);
        when(expenseService.getSummaryByCategory(MONTH)).thenReturn(summary);

        BudgetStatus expected = new BudgetStatus(VALID_CATEGORY, MONTH,
            new BigDecimal("7000.00"), new BigDecimal(spent),
            new BigDecimal(remaining), exceeded);

        assertEquals(expected, service.getBudgetStatus(VALID_CATEGORY, MONTH));
    }
}
