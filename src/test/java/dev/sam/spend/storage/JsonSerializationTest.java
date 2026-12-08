package dev.sam.spend.storage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

import dev.sam.spend.model.Budget;
import dev.sam.spend.model.Category;
import dev.sam.spend.model.Expense;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.exc.MismatchedInputException;
import tools.jackson.databind.json.JsonMapper;

/**
 * JsonSerializationTest
 */
public class JsonSerializationTest {

    private static final Category VALID_CATEGORY = new Category("food");
    private static final Category TRANSPORT_CATEGORY = new Category("transport");
    private static final LocalDate VALID_DATE = LocalDate.of(2026, 11, 28);
	private final JsonMapper mapper = JsonMappers.STORAGE;

	@Test
	void expenseRoundTrip() {
	    Expense expense = new Expense(1L, new BigDecimal("50.00"), VALID_CATEGORY, "Lunch", VALID_DATE);

		String json = mapper.writeValueAsString(expense);
		System.out.println(json);
		Expense restored = mapper.readValue(json, Expense.class);

		assertEquals(expense, restored);
	}

	@Test
	void budgetRoundTrip() {
	    Budget budget = new Budget(VALID_CATEGORY, new BigDecimal("700.00"));

		String json = mapper.writeValueAsString(budget);
		Budget restored = mapper.readValue(json, Budget.class);

		assertEquals(budget, restored);
	}

	@Test
    void appStateRoundTrip() {
        List<Expense> expenses = List.of(
                new Expense(1L, new BigDecimal("50.00"), VALID_CATEGORY, "Lunch", VALID_DATE),
                new Expense(2L, new BigDecimal("18.50"), TRANSPORT_CATEGORY, "Metro pass", VALID_DATE.plusDays(1))
        );
        List<Budget> budgets = List.of(
                new Budget(VALID_CATEGORY, new BigDecimal("700.00")),
                new Budget(TRANSPORT_CATEGORY, new BigDecimal("200.00"))
        );
        AppState original = new AppState(3L, expenses, budgets);

        String json = mapper.writeValueAsString(original);
        AppState restored = mapper.readValue(json, AppState.class);

        assertEquals(original, restored);
    }

	@Test
	void emptyStateRoundTrip() {
	    AppState original = AppState.empty();

		String json = mapper.writeValueAsString(original);
		AppState restored = mapper.readValue(json, AppState.class);

		assertEquals(original, restored);
	}

	@Test
	void dateIsWrittenAsIsoString() {
        Expense expense = new Expense(1L, new BigDecimal("50.00"), VALID_CATEGORY, "Lunch", VALID_DATE);

        String json = mapper.writeValueAsString(expense);
        JsonNode root = mapper.readTree(json);
        JsonNode dateNode = root.path("date");

        assertFalse(dateNode.isMissingNode(), "Expected 'date' field in JSON");
        assertFalse(dateNode.isArray(), "Date should not be serialized as a JSON array");
        assertTrue(dateNode.isString(), "Date should be serialized as a JSON string");
        assertEquals("2026-11-28", dateNode.asString());
	}

	@Test
	void budgetJsonHasNoIdField() {
        Budget budget = new Budget(VALID_CATEGORY, new BigDecimal("700.00"));

        String json = mapper.writeValueAsString(budget);
        JsonNode root = mapper.readTree(json);
        JsonNode idNode = root.path("id");

        assertTrue(idNode.isMissingNode(), "'id' field should be ignored");
        assertFalse(root.path("category").isMissingNode(), "Expected 'category' field in JSON");
        assertFalse(root.path("limit").isMissingNode(), "Expected 'limit' field in JSON");
	}

	@Test
	void unknownFieldIsRejected() {
        String jsonWithExtraField = """
            {
                "id": 1,
                "amount": 50.00,
                "category": "food",
                "note": "Lunch",
                "date": "2026-11-28",
                "unexpectedField": "surprise"
            }
            """;

        assertThrows(
            MismatchedInputException.class,
            () -> mapper.readValue(jsonWithExtraField, Expense.class)
        );
	}

	@Test
	void invalidStateIsRejected() {
        String jsonWithDuplicateIds = """
                {
                  "nextExpenseId": 5,
                  "expenses": [
                    {
                      "id": 1,
                      "amount": 50.00,
                      "category": "food",
                      "note": "Lunch",
                      "date": "2026-11-28"
                    },
                    {
                      "id": 1,
                      "amount": 18.50,
                      "category": "transport",
                      "note": "Metro pass",
                      "date": "2026-11-29"
                    }
                  ],
                  "budgets": []
                }
                """;

        JacksonException ex = assertThrows(
                JacksonException.class,
                () -> mapper.readValue(jsonWithDuplicateIds, AppState.class)
        );

        Throwable cause = ex.getCause();
        assertInstanceOf(IllegalArgumentException.class, cause);
        assertTrue(cause.getMessage().contains("Invalid expense ID"));
	}

	@Test
	void constructorRejectsDuplicateExpenseIds() {
        List<Expense> expenses = List.of(
                new Expense(1L, new BigDecimal("50.00"), VALID_CATEGORY, "Lunch", VALID_DATE),
                new Expense(1L, new BigDecimal("18.50"), TRANSPORT_CATEGORY, "Metro pass", VALID_DATE.plusDays(1))
        );

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> new AppState(5L, expenses, List.of())
        );
        assertEquals("Invalid expense ID: 1", ex.getMessage());
	}
}
