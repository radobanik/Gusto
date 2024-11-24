package gusto.persistence;

import com.github.sviperll.result4j.Result;
import gusto.common.enums.BaseUnit;
import gusto.common.utils.Error;
import gusto.persistence.entities.*;
import gusto.persistence.repository.CategoryRepositoryBaseImpl;
import gusto.persistence.repository.IngredientRepositoryBaseImpl;
import gusto.persistence.repository.RecipeRepositoryBaseImpl;
import gusto.persistence.repository.UnitRepositoryBaseImpl;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

public class RecipeIngredientRepositoryTest extends DALTestsBase {


    private final IngredientEntity ingredient = new IngredientEntity(1, "Tomato", 1);

    private final CategoryEntity category = new CategoryEntity(1, "Main Course", "Black");

    private final RecipeEntity recipe = new RecipeEntity(1, "Tomato Soup", "Delicious tomato soup", null, category, 1, "Boil tomatoes", 4, 30, null);

    private final UnitEntity unit = new UnitEntity(1, "GRAM", BaseUnit.GRAM, 10, false);

    @BeforeEach
    public void setUp() {
        dbContext.cleanDatabase();

        addSeedEntitiesToDatabase();
    }

    @AfterEach
    public void tearDown() {
        dbContext.dropAllTables();
    }

    private void addSeedEntitiesToDatabase() {
        new CategoryRepositoryBaseImpl(dbContext, logger).add(category);
        new IngredientRepositoryBaseImpl(dbContext, logger).add(ingredient);
        new RecipeRepositoryBaseImpl(dbContext, logger).add(recipe);
        new UnitRepositoryBaseImpl(dbContext, logger).add(unit);
    }

    @Test
    public void testAddRecipeIngredient() {
        var recipeIngredient = new RecipeIngredientEntity(
                ingredient,
                ingredient.id(),
                recipe,
                recipe.id(),
                500,
                unit,
                unit.id()
        );

        var result = recipeIngredientRepository.add(recipeIngredient);
        assertInstanceOf(Result.Success.class, result, "Recipe ingredient should be added successfully.");
    }

    @Test
    public void testUpdateRecipeIngredient() {
        var originalRecipeIngredient = new RecipeIngredientEntity(
                ingredient,
                ingredient.id(),
                recipe,
                recipe.id(),
                200,
                unit,
                unit.id()
        );

        var addResult = recipeIngredientRepository.add(originalRecipeIngredient);
        assertInstanceOf(Result.Success.class, addResult, "Original recipe ingredient should be added successfully.");

        var updatedRecipeIngredient = new RecipeIngredientEntity(
                ((Result.Success<RecipeIngredientEntity, Error>) addResult).result().id(),
                ingredient,
                ingredient.id(),
                recipe,
                recipe.id(),
                250,
                unit,
                unit.id()
        );
        var updateResult = recipeIngredientRepository.update(updatedRecipeIngredient);
        assertInstanceOf(Result.Success.class, updateResult, "Recipe ingredient should be updated successfully.");

        // Retrieve the updated recipe ingredient
        var retrievedIngredient = recipeIngredientRepository.getById(((Result.Success<RecipeIngredientEntity, Error>) addResult).result().id());
        assertInstanceOf(Result.Success.class, retrievedIngredient, "Recipe ingredient should be retrievable after update.");
        assertEquals(250, ((Result.Success<RecipeIngredientEntity, Error>) retrievedIngredient).result().quantity(), "Updated quantity should match.");
    }

    @Test
    public void testDeleteRecipeIngredient() {
        // Add a recipe ingredient first
        var recipeIngredient = new RecipeIngredientEntity(
                ingredient,
                ingredient.id(),
                recipe,
                recipe.id(),
                300,
                unit,
                unit.id()
        );

        var addResult = recipeIngredientRepository.add(recipeIngredient);
        assertInstanceOf(Result.Success.class, addResult, "Recipe ingredient should be added successfully.");

        // Now delete the recipe ingredient
        var deleteResult = recipeIngredientRepository.delete(((Result.Success<RecipeIngredientEntity, Error>) addResult).result().id());
        assertInstanceOf(Result.Success.class, deleteResult, "Recipe ingredient should be deleted successfully.");

        // Try to retrieve the deleted recipe ingredient
        var retrievedAfterDelete = recipeIngredientRepository.getById(((Result.Success<RecipeIngredientEntity, Error>) addResult).result().id());
        assertInstanceOf(Result.Error.class, retrievedAfterDelete, "Retrieving deleted recipe ingredient should fail.");
    }

    @Test
    public void testGetAllRecipeIngredients() {
        // Add a couple of recipe ingredients
        recipeIngredientRepository.add(new RecipeIngredientEntity(ingredient, ingredient.id(), recipe, recipe.id(), 500, null, unit.id()));

        recipeIngredientRepository.add(new RecipeIngredientEntity(ingredient, ingredient.id(), recipe, recipe.id(), 3, null, unit.id()));

        // Retrieve all recipe ingredients
        var allIngredientsResult = recipeIngredientRepository.getAll();
        assertInstanceOf(Result.Success.class, allIngredientsResult, "Should retrieve all recipe ingredients successfully.");
        assertEquals(2, ((Result.Success<List<RecipeIngredientEntity>, Error>) allIngredientsResult).result().size(), "Should return two recipe ingredients.");
    }

    @Test
    public void testGetRecipeIngredientByIdNotFound() {
        var result = recipeIngredientRepository.getById(999); // Non-existent ID
        assertInstanceOf(Result.Error.class, result, "Retrieving non-existent recipe ingredient should fail.");
    }
}
