package gusto.persistence.repository.interfaces;

import com.github.sviperll.result4j.Result;

import java.util.List;

public interface Repository<T> {

    Result<T, String> add(T entity);

    Result<T, String> update(T entity);

    Result<Void, String> delete(int id);

    Result<T, String> getById(int id);

    Result<List<T>, String> getAll();
}