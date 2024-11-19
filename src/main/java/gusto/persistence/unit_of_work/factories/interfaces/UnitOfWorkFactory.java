package gusto.persistence.unit_of_work.factories.interfaces;

import gusto.persistence.unit_of_work.exceptions.UnitOfWorkException;
import gusto.persistence.unit_of_work.interfaces.UnitOfWork;

public interface UnitOfWorkFactory {
    UnitOfWork Create() throws UnitOfWorkException;
}
