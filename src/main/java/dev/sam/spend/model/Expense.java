package dev.sam.spend.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

import dev.sam.spend.storage.Identifiable;

public record Expense (
    Long id,
    BigDecimal amount,
    Category category,
    String note,
    LocalDate date
) implements Identifiable<Long> {

    public Expense(BigDecimal amount, Category category, String note, LocalDate date) {
        this(null, amount, category, note, date);
    }

    public Expense {
        if(id != null && id <= 0) {
            throw new IllegalArgumentException(
                "Expense ID must be positive."
            );
        }

        Objects.requireNonNull(amount, "Amount cannot be null");
        Objects.requireNonNull(category, "Category cannot be null");
        Objects.requireNonNull(date, "Date cannot be null");

        if(amount.signum() <= 0) {
            throw new IllegalArgumentException(
                "Amount must be positive."
            );
        }

        if(amount.scale() > 2) {
            throw new IllegalArgumentException(
                "Amount cannot have more than 2 decimal places."
            );
        }

        amount = amount.setScale(2);
        note = note == null ? "" : note.trim();
    }

    @Override
    public Long getId() {
        return id;
    }
}
