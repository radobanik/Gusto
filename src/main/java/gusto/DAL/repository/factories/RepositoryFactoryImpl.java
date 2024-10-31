package gusto.DAL.repository.factories;

import gusto.AppContext;
import gusto.DAL.repository.factories.interfaces.RepositoryFactory;
import gusto.DAL.repository.interfaces.Repository;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

@Component
public class RepositoryFactoryImpl implements RepositoryFactory {

    public <T extends Repository<?>> T createRepository(Class<T> repositoryClass) {
        return  AppContext.getContext().getBean(repositoryClass);
    }
}