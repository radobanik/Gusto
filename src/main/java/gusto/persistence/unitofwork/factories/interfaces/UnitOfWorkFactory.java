package gusto.persistence.unitofwork.factories.interfaces;

import gusto.persistence.unitofwork.exceptions.UnitOfWorkException;
import gusto.persistence.unitofwork.interfaces.UnitOfWork;

public interface UnitOfWorkFactory {
    UnitOfWork Create() throws UnitOfWorkException;
}
