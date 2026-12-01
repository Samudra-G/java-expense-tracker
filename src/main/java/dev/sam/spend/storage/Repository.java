package dev.sam.spend.storage;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

public interface Repository<T extends Identifiable<ID>, ID> {
     T save(T entity);
     Optional<T> findById(ID id);
     List<T> findAll();
     boolean deleteById(ID id);

    default ID extractID(T entity) {
        return Objects.requireNonNull(
            entity, "Entity cannot be null"
        ).getId();
     }
}
