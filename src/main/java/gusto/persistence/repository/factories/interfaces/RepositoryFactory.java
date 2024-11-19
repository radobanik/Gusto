package gusto.persistence.repository.factories.interfaces;

import gusto.persistence.repository.interfaces.Repository;

public interface RepositoryFactory {
    <T extends Repository<?>> T createRepository(Class<T> repositoryClass);
}
