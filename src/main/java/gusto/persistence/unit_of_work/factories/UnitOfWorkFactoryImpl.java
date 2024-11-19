package gusto.persistence.unit_of_work.factories;

import gusto.persistence.database.factories.interfaces.DbContextFactory;
import gusto.persistence.database.interfaces.DbContext;
import gusto.persistence.repository.factories.RepositoryFactoryImpl;
import gusto.persistence.unit_of_work.UnitOfWorkImpl;
import gusto.persistence.unit_of_work.exceptions.UnitOfWorkException;
import gusto.persistence.unit_of_work.factories.interfaces.UnitOfWorkFactory;
import gusto.persistence.unit_of_work.interfaces.UnitOfWork;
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
