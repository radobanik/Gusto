package gusto.DAL;

import com.github.sviperll.result4j.Result;
import gusto.APP.config.ConfigLoader;
import gusto.COMMON.enums.BaseUnit;
import gusto.DAL.database.H2DbContext;
import gusto.DAL.entities.*;
import gusto.DAL.repository.*;
import gusto.DAL.repository.interfaces.RecipeIngredientRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class RecipeIngredientRepositoryTest {

    private RecipeIngredientRepository recipeIngredientRepository;
    private H2DbContext dbContext;

    private final IngredientEntity ingredient = new IngredientEntity(1, "Tomato", 1);

    private final CategoryEntity category = new CategoryEntity(1, "Main Course","Black");

    private final RecipeEntity recipe = new RecipeEntity(1, "Tomato Soup", "Delicious tomato soup", null, category, 1, "Boil tomatoes", 4, 30, null);

    private final UnitEntity unit = new UnitEntity(1,"GRAM", BaseUnit.GRAM,10);

    @BeforeEach
    public void setUp() {
        dbContext = new H2DbContext(ConfigLoader.getDatabaseConfig());
        recipeIngredientRepository = new RecipeIngredientRepositoryImpl(dbContext);
        dbContext.cleanDatabase();

        new CategoryRepositoryImpl(dbContext).add(category);
        new IngredientRepositoryImpl(dbContext).add(ingredient);
        new RecipeRepositoryImpl(dbContext).add(recipe);
        new UnitRepositoryImpl(dbContext).add(unit);
    }

    @AfterEach
    public void tearDown() {
        dbContext.dropAllTables();
    }

    @Test
    public void testAddRecipeIngredient() {
        RecipeIngredientEntity recipeIngredient = new RecipeIngredientEntity(
                ingredient,
                ingredient.id(),
                recipe,
                recipe.id(),
                500,
                unit,
                unit.id()
        );

        Result<RecipeIngredientEntity, String> result = recipeIngredientRepository.add(recipeIngredient);
        assertInstanceOf(Result.Success.class, result, "Recipe ingredient should be added successfully.");
        assertNotNull(((Result.Success<RecipeIngredientEntity, String>) result).result().id(), "ID should not be null after insertion.");
    }

    @Test
    public void testUpdateRecipeIngredient() {
        RecipeIngredientEntity originalRecipeIngredient = new RecipeIngredientEntity(
                ingredient,
                ingredient.id(),
                recipe,
                recipe.id(),
                200,
                unit,
                unit.id()
        );

        Result<RecipeIngredientEntity, String> addResult = recipeIngredientRepository.add(originalRecipeIngredient);
        assertInstanceOf(Result.Success.class, addResult, "Original recipe ingredient should be added successfully.");

        RecipeIngredientEntity updatedRecipeIngredient = new RecipeIngredientEntity(
                ((Result.Success<RecipeIngredientEntity, String>) addResult).result().id(),
                ingredient,
                ingredient.id(),
                recipe,
                recipe.id(),
                250,
                unit,
                unit.id()
        );
        Result<RecipeIngredientEntity, String> updateResult = recipeIngredientRepository.update(updatedRecipeIngredient);
        assertInstanceOf(Result.Success.class, updateResult, "Recipe ingredient should be updated successfully.");

        // Retrieve the updated recipe ingredient
        Result<RecipeIngredientEntity, String> retrievedIngredient = recipeIngredientRepository.getById(((Result.Success<RecipeIngredientEntity, String>) addResult).result().id());
        assertInstanceOf(Result.Success.class, retrievedIngredient, "Recipe ingredient should be retrievable after update.");
        assertEquals(250, ((Result.Success<RecipeIngredientEntity, String>) retrievedIngredient).result().quantity(), "Updated quantity should match.");
    }

    @Test
    public void testDeleteRecipeIngredient() {
        // Add a recipe ingredient first
        RecipeIngredientEntity recipeIngredient = new RecipeIngredientEntity(
                ingredient,
                ingredient.id(),
                recipe,
                recipe.id(),
                300,
                unit,
                unit.id()
        );

        Result<RecipeIngredientEntity, String> addResult = recipeIngredientRepository.add(recipeIngredient);
        assertInstanceOf(Result.Success.class, addResult, "Recipe ingredient should be added successfully.");

        // Now delete the recipe ingredient
        Result<Void, String> deleteResult = recipeIngredientRepository.delete(((Result.Success<RecipeIngredientEntity, String>) addResult).result().id());
        assertInstanceOf(Result.Success.class, deleteResult, "Recipe ingredient should be deleted successfully.");

        // Try to retrieve the deleted recipe ingredient
        Result<RecipeIngredientEntity, String> retrievedAfterDelete = recipeIngredientRepository.getById(((Result.Success<RecipeIngredientEntity, String>) addResult).result().id());
        assertInstanceOf(Result.Error.class, retrievedAfterDelete, "Retrieving deleted recipe ingredient should fail.");
    }

    @Test
    public void testGetAllRecipeIngredients() {
        // Add a couple of recipe ingredients
        recipeIngredientRepository.add(new RecipeIngredientEntity(ingredient, ingredient.id(), recipe, recipe.id(), 500, null, unit.id()));

        recipeIngredientRepository.add(new RecipeIngredientEntity(ingredient, ingredient.id(), recipe, recipe.id(), 3, null, unit.id()));

        // Retrieve all recipe ingredients
        Result<List<RecipeIngredientEntity>, String> allIngredientsResult = recipeIngredientRepository.getAll();
        assertInstanceOf(Result.Success.class, allIngredientsResult, "Should retrieve all recipe ingredients successfully.");
        assertEquals(2, ((Result.Success<List<RecipeIngredientEntity>, String>) allIngredientsResult).result().size(), "Should return two recipe ingredients.");
    }

    @Test
    public void testGetRecipeIngredientByIdNotFound() {
        Result<RecipeIngredientEntity, String> result = recipeIngredientRepository.getById(999); // Non-existent ID
        assertInstanceOf(Result.Error.class, result, "Retrieving non-existent recipe ingredient should fail.");
    }
}
