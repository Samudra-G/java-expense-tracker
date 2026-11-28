package dev.sam.spend.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;

public class ExpenseTest {

    // Helper constants for valid inputs to keep individual tests clean
    private static final Category VALID_CATEGORY = new Category("food");
    private static final LocalDate VALID_DATE = LocalDate.of(2026, 11, 28);

    @Test
    void shouldNormalizeAmountScaleToTwoDecimalPlaces() {
        Expense expense = new Expense(
            1L,
            new BigDecimal("249.5"),
            VALID_CATEGORY,
            "  Lunch  ",
            VALID_DATE
        );

        // BigDecimal.equals checks both value AND scale (249.50 != 249.5)
        assertEquals(new BigDecimal("249.50"), expense.amount());
        assertEquals("Lunch", expense.note());
    }

    @Test
    void shouldRejectAmountWithMoreThanTwoDecimalPlaces() {
        assertThrows(IllegalArgumentException.class, () ->
            new Expense(1L, new BigDecimal("249.999"), VALID_CATEGORY, "Coffee", VALID_DATE)
        );
    }

    @Test
    void shouldRejectZeroAmount() {
        assertThrows(IllegalArgumentException.class, () ->
            new Expense(1L, BigDecimal.ZERO, VALID_CATEGORY, "Freebie", VALID_DATE)
        );
    }

    @Test
    void shouldRejectNullCategory() {
        assertThrows(NullPointerException.class, () ->
            new Expense(1L, new BigDecimal("10.00"), null, "Note", VALID_DATE)
        );
    }

    @Test
    void shouldRejectNullDate() {
        assertThrows(NullPointerException.class, () ->
            new Expense(1L, new BigDecimal("10.00"), VALID_CATEGORY, "Note", null)
        );
    }

    @Test
    void shouldRejectZeroId() {
        assertThrows(IllegalArgumentException.class, () ->
            new Expense(0L, new BigDecimal("10.00"), VALID_CATEGORY, "Note", VALID_DATE)
        );
    }

    @Test
    void categoriesShouldWorkAsEquivalentMapKeys() {
        Map<Category, Integer> map = new HashMap<>();
        map.put(new Category("Food"), 100);

        assertEquals(
            100,
            map.get(new Category("FOOD"))
        );
    }
}
