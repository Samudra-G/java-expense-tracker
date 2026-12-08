package dev.sam.spend.model;

import java.util.Locale;
import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public final class Category implements Comparable<Category>{
    private final String name;

    @JsonCreator
    public Category(String name) {
        if(name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                "Category cannot be empty."
            );
        }
        this.name = name.trim().toLowerCase(Locale.ROOT);
    }

    @JsonValue
    public String name() {
        return name;
    }

    @Override
    public boolean equals(Object obj) {
        if(this == obj) return true;

        if(!(obj instanceof Category other)) {
            return false;
        }

        return name.equals(other.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name);
    }

    @Override
    public String toString() {
        return name;
    }

    @Override
    public int compareTo(Category other) {
        return this.name.compareTo(other.name());
    }
}
