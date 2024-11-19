package gusto.persistence.repository.factories;

import gusto.AppContext;
import gusto.persistence.repository.factories.interfaces.RepositoryFactory;
import gusto.persistence.repository.interfaces.Repository;
import org.springframework.stereotype.Component;

@Component
public class RepositoryFactoryImpl implements RepositoryFactory {

    public <T extends Repository<?>> T createRepository(Class<T> repositoryClass) {
        return AppContext.getContext().getBean(repositoryClass);
    }
}