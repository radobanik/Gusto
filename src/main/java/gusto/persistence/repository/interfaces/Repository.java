package gusto.persistence.repository.interfaces;

import com.github.sviperll.result4j.Result;
import gusto.common.utils.Error;

import java.util.List;

public interface Repository<T> {

    Result<T, Error> add(T entity);

    Result<T, Error> update(T entity);

    Result<Void, Error> delete(int id);

    Result<T, Error> getById(int id);

    Result<List<T>, Error> getAll();
}