package gusto.DAL.unit_of_work.interfaces;

import gusto.DAL.repository.interfaces.Repository;
import gusto.DAL.unit_of_work.exceptions.UnitOfWorkException;

public interface UnitOfWork extends AutoCloseable {
    void commit() throws UnitOfWorkException;

    void rollback() throws UnitOfWorkException;

    <T extends Repository<?>> T getRepository(Class<T> repositoryClass);
}

