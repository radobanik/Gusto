package gusto.persistence.unitofwork.interfaces;

import gusto.persistence.repository.interfaces.Repository;
import gusto.persistence.unitofwork.exceptions.UnitOfWorkException;

public interface UnitOfWork extends AutoCloseable {
    void commit() throws UnitOfWorkException;

    void rollback() throws UnitOfWorkException;

    <T extends Repository<?>> T getRepository(Class<T> repositoryClass);
}

