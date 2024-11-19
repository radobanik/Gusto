package gusto.persistence.unitofwork.factories;

import gusto.persistence.database.factories.interfaces.DbContextFactory;
import gusto.persistence.database.interfaces.DbContext;
import gusto.persistence.repository.factories.RepositoryFactoryImpl;
import gusto.persistence.unitofwork.UnitOfWorkImpl;
import gusto.persistence.unitofwork.exceptions.UnitOfWorkException;
import gusto.persistence.unitofwork.factories.interfaces.UnitOfWorkFactory;
import gusto.persistence.unitofwork.interfaces.UnitOfWork;
import org.springframework.stereotype.Component;

@Component
public class UnitOfWorkFactoryImpl implements UnitOfWorkFactory {

    private final DbContextFactory<DbContext> _dbContextFactory;

    public UnitOfWorkFactoryImpl(DbContextFactory<DbContext> dbContextFactory) {
        _dbContextFactory = dbContextFactory;
    }

    public UnitOfWork Create() throws UnitOfWorkException {
        return new UnitOfWorkImpl(_dbContextFactory.CreateDbContext(), new RepositoryFactoryImpl());
    }
}
