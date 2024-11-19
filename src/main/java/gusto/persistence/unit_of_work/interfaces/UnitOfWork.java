package gusto.persistence.unit_of_work.interfaces;

import gusto.persistence.repository.interfaces.Repository;
import gusto.persistence.unit_of_work.exceptions.UnitOfWorkException;

public interface UnitOfWork extends AutoCloseable {
    void commit() throws UnitOfWorkException;

    void rollback() throws UnitOfWorkException;

    <T extends Repository<?>> T getRepository(Class<T> repositoryClass);
}

