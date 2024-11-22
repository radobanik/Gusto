package gusto.persistence;

import gusto.AppContext;
import gusto.common.utils.logger.interfaces.Logger;
import gusto.persistence.database.interfaces.DbContext;
import gusto.persistence.repository.interfaces.*;

public abstract class DALTestsBase {

    protected final DbContext dbContext;
    protected final Logger logger;
    protected final RecipeIngredientRepository recipeIngredientRepository;
    protected final UnitRepository unitRepository;
    protected final RecipeRepository recipeRepository;
    protected final IngredientRepository ingredientRepository;
    protected final CategoryRepository categoryRepository;

    DALTestsBase() {
        dbContext = AppContext.getClass(DbContext.class);
        logger = AppContext.getClass(Logger.class);
        recipeIngredientRepository = AppContext.getClass(RecipeIngredientRepository.class);
        unitRepository = AppContext.getClass(UnitRepository.class);
        recipeRepository = AppContext.getClass(RecipeRepository.class);
        ingredientRepository = AppContext.getClass(IngredientRepository.class);
        categoryRepository = AppContext.getClass(CategoryRepository.class);
    }
}
