package repositories;

import java.util.List;
import java.util.Optional;

public interface Repository<T, ID> {

    // Create
    void save(T entity);

    // Read
    Optional<T> findById(ID id);
    List<T> findAll();

    // Update
    void update(T entity);

    // Delete
    void delete(ID id);
}