package gusto.DAL.unit_of_work.interfaces;

import gusto.DAL.unit_of_work.exceptions.UnitOfWorkException;

public interface IUnitOfWork extends AutoCloseable {
    void commit() throws UnitOfWorkException;
    void rollback() throws UnitOfWorkException;
}

