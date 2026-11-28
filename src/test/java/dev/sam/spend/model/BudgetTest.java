package dev.sam.spend.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

public class BudgetTest {

    private static final Category VALID_CATEGORY = new Category("food");

    @Test
    void shouldNormalizeLimitScaleToTwoDecimalPlaces() {
        Budget budget = new Budget(
            VALID_CATEGORY,
            new BigDecimal("599.5")
        );

        assertEquals(new BigDecimal("599.50"), budget.limit());
    }

    @Test
    void shouldRejectLimitWithMoreThanTwoDecimalPlaces() {
        assertThrows(IllegalArgumentException.class, () ->
            new Budget(VALID_CATEGORY, new BigDecimal("249.999"))
        );
    }

    @Test
    void shouldRejectZeroAmount() {
        assertThrows(IllegalArgumentException.class, () ->
            new Budget(VALID_CATEGORY, BigDecimal.ZERO)
        );
    }
}
