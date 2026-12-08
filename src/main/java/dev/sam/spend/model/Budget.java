package dev.sam.spend.model;

import java.math.BigDecimal;
import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonIgnore;

import dev.sam.spend.storage.Identifiable;

public record Budget(
    Category category,
    BigDecimal limit
) implements Identifiable<Category> {

    public Budget {
        Objects.requireNonNull(category, "Category cannot be null");
        Objects.requireNonNull(limit, "Budget limit cannot be null");

        if(limit.signum() <= 0) {
            throw new IllegalArgumentException(
                "Budget limit must be positive"
            );
        }

        if(limit.scale() > 2) {
            throw new IllegalArgumentException(
                "Budget limit cannot have more than 2 decimal places"
            );
        }

        limit = limit.setScale(2);
    }

    @JsonIgnore
    @Override
    public Category getId() {
        return category();
    }
}
