package dev.sam.spend.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

public class CategoryTest {

    @Test
   	void shouldTrimAndLowerCase() {
        Category category = new Category("  Groceries  ");
        assertEquals("groceries", category.name());
    }

    @Test
    void shouldRejectNullOrBlankName() {
        assertThrows(IllegalArgumentException.class, () -> new Category(null));
        assertThrows(IllegalArgumentException.class, () -> new Category("   "));
    }

    @Test
    void shouldConsiderNormalizedCategoriesEqual() {
        Category c1 = new Category("Food");
        Category c2 = new Category("  food ");

        assertEquals(c1, c2);
        assertEquals(c1.hashCode(), c2.hashCode());
    }
}
