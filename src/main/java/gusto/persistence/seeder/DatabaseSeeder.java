package gusto.persistence.seeder;

import gusto.common.utils.logger.interfaces.Logger;
import gusto.persistence.repository.interfaces.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class DatabaseSeeder {

    private static final Seeds seeds = new Seeds();
    private final Logger logger;
    private final UnitRepository unitRepository;
    private final IngredientRepository ingredientRepository;
    private final CategoryRepository categoryRepository;
    private final RecipeRepository recipeRepository;
    private final RecipeIngredientRepository recipeIngredientRepository;

    @Autowired
    public DatabaseSeeder(Logger logger, UnitRepository unitRepository, IngredientRepository ingredientRepository,
                          CategoryRepository categoryRepository, RecipeRepository recipeRepository,
                          RecipeIngredientRepository recipeIngredientRepository) {
        this.logger = logger;
        this.unitRepository = unitRepository;
        this.ingredientRepository = ingredientRepository;
        this.categoryRepository = categoryRepository;
        this.recipeRepository = recipeRepository;
        this.recipeIngredientRepository = recipeIngredientRepository;
    }

    public void SeedDatabase() {
        logger.logInfo("Starting seeding database...");
        seedUnits();
        seedIngredients();
        seedCategories();
        seedRecipes();
        seedRecipeIngredients();
        logger.logInfo("Finished seeding database");
    }

    private void seedUnits() {
        for (var unit : seeds.getUnits()) {
            if (unitRepository.getById(unit.id()).isError()) {
                unitRepository.add(unit);
            }
        }
    }

    private void seedIngredients() {
        for (var ingredient : seeds.getIngredients()) {
            if (ingredientRepository.getById(ingredient.id()).isError()) {
                ingredientRepository.add(ingredient);
            }

        }
    }

    private void seedCategories() {
        for (var category : seeds.getCategories()) {
            if (categoryRepository.getById(category.id()).isError()) {
                categoryRepository.add(category);
            }
        }
    }

    private void seedRecipes() {
        for (var recipe : seeds.getRecipes()) {
            if (recipeRepository.getById(recipe.id()).isError()) {
                recipeRepository.add(recipe);
            }
        }
    }

    private void seedRecipeIngredients() {
        for (var recipeIngredient : seeds.getRecipeIngredients()) {
            if (recipeIngredientRepository.getById(recipeIngredient.id()).isError()) {
                recipeIngredientRepository.add(recipeIngredient);
            }
        }
    }
}
