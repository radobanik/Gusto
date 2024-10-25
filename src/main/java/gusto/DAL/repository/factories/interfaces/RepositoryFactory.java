package gusto.DAL.repository.factories.interfaces;

import gusto.DAL.database.interfaces.DbContext;

public interface RepositoryFactory {
    <T> T createRepository(Class<T> repositoryClass, DbContext dbContext);
}
