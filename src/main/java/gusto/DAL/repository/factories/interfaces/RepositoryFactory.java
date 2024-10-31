package gusto.DAL.repository.factories.interfaces;

import gusto.DAL.database.interfaces.DbContext;
import gusto.DAL.repository.interfaces.Repository;

public interface RepositoryFactory {
    <T extends Repository<?>> T createRepository(Class<T> repositoryClass);
}
