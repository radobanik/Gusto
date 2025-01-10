package gusto.persistence.seeder;

import gusto.business.models.UnitModel;
import gusto.common.enums.BaseUnit;
import gusto.common.utils.logger.interfaces.Logger;
import gusto.persistence.entities.UnitEntity;
import gusto.persistence.repository.interfaces.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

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

    public void SeedMandatory() {
        List<UnitEntity> units = List.of(
                new UnitEntity(1, "Milliliter", BaseUnit.MILLILITER, 1, true),
                new UnitEntity(2, "Gram", BaseUnit.GRAM, 1, true),
                new UnitEntity(3, "Pieces", BaseUnit.PIECES, 1, true));

        units.forEach(u -> unitRepository.add(u));
    }

    private void seedUnits() {
        for (var unit : seeds.getUnits()) {
            if (unitRepository.getByName(unit.name()).isError()) {
                unitRepository.add(unit);
            }
        }
    }

    private void seedIngredients() {
        for (var ingredient : seeds.getIngredients()) {
            if (ingredientRepository.getByName(ingredient.name()).isError()) {
                ingredientRepository.add(ingredient);
            }

        }
    }

    private void seedCategories() {
        for (var category : seeds.getCategories()) {
            if (categoryRepository.getByName(category.name()).isError()) {
                categoryRepository.add(category);
            }
        }
    }

    private void seedRecipes() {
        for (var recipe : seeds.getRecipes()) {
            if (recipeRepository.getByName(recipe.name()).isError()) {
                recipeRepository.add(recipe);
            }
        }
    }

    private void seedRecipeIngredients() {
        for (var recipeIngredient : seeds.getRecipeIngredients()) {
            if (recipeIngredientRepository.getById(recipeIngredient.id()).isError() && !recipeIngredientRepository.getByIngredientId(recipeIngredient.ingredientId()).isError() && !recipeIngredientRepository.getByRecipeId(recipeIngredient.recipeId()).isError() && !recipeIngredientRepository.getByUnitId(recipeIngredient.unitId()).isError()) {
                recipeIngredientRepository.add(recipeIngredient);
            }
        }
    }
}
