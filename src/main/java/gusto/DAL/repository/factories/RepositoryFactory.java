package gusto.DAL.repository.factories;

import gusto.DAL.database.interfaces.DbContext;
import gusto.DAL.repository.*;
import gusto.DAL.repository.factories.interfaces.IRepositoryFactory;
import gusto.DAL.repository.interfaces.*;

public class RepositoryFactory implements IRepositoryFactory {

    public <T> T createRepository(Class<T> repositoryClass, DbContext dbContext) {
        if (repositoryClass.equals(CategoryRepository.class)) {
            return repositoryClass.cast(new CategoryRepositoryImpl(dbContext));
        } else if (repositoryClass.equals(IngredientRepository.class)) {
            return repositoryClass.cast(new IngredientRepositoryImpl(dbContext));
        } else if (repositoryClass.equals(RecipeIngredientRepository.class)) {
            return repositoryClass.cast(new RecipeIngredientRepositoryImpl(dbContext));
        } else if (repositoryClass.equals(RecipeRepository.class)) {
            return repositoryClass.cast(new RecipeRepositoryImpl(dbContext));
        } else if (repositoryClass.equals(UnitRepository.class)) {
            return repositoryClass.cast(new UnitRepositoryImpl(dbContext));
        }

        throw new IllegalArgumentException("No repository found for " + repositoryClass.getName());
    }
}

