package gusto.DAL.repository.interfaces;

import java.util.List;

public interface CrudRepository<T> {

    void add(T entity);

    void update(T entity);

    void delete(int id);

    T getById(int id);

    List<T> getAll();
}
