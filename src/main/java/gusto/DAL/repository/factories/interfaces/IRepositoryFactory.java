package gusto.DAL.repository.factories.interfaces;

import gusto.DAL.database.interfaces.DbContext;

public interface IRepositoryFactory {
    <T> T createRepository(Class<T> repositoryClass, DbContext dbContext);
}
