package gusto.DAL;

import com.github.sviperll.result4j.Result;
import gusto.APP.config.ConfigLoader;
import gusto.DAL.database.H2DbContext;
import gusto.DAL.entities.CategoryEntity;
import gusto.DAL.entities.RecipeEntity;
import gusto.DAL.entities.RecipeIngredientEntity;
import gusto.DAL.repository.CategoryRepositoryImpl;
import gusto.DAL.repository.RecipeRepositoryImpl;
import gusto.DAL.repository.interfaces.RecipeRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class RecipeRepositoryTest {

    private final CategoryEntity category = new CategoryEntity(1, "Main Course","Black");
    private RecipeRepository recipeRepository;
    private H2DbContext dbContext;

    @BeforeEach
    public void setUp() {
        dbContext = new H2DbContext(ConfigLoader.getDatabaseConfig());
        recipeRepository = new RecipeRepositoryImpl(dbContext);
        dbContext.cleanDatabase();
        new CategoryRepositoryImpl(dbContext).add(category);
    }

    @AfterEach
    public void tearDown() {
        dbContext.dropAllTables();
    }

    @Test
    public void testAddRecipe() {
        var recipe = new RecipeEntity(
                "Spaghetti Bolognese",
                "Delicious pasta with meat sauce.",
                new ArrayList<>(),
                category,
                1,
                "Cook spaghetti, prepare sauce.",
                4,
                30,
                LocalDateTime.now()
        );

        Result<RecipeEntity, String> result = recipeRepository.add(recipe);
        assertInstanceOf(Result.Success.class, result, "Recipe should be added successfully.");
        assertNotNull(((Result.Success<RecipeEntity, String>) result).result().id(), "ID should not be null after insertion.");
    }

    @Test
    public void testUpdateRecipe() {
        // First add a recipe to update
        RecipeEntity originalRecipe = new RecipeEntity(
                "Pancakes",
                "Fluffy pancakes.",
                new ArrayList<>(),
                category,
                1,
                "Mix ingredients, cook on skillet.",
                2,
                15,
                LocalDateTime.now()
        );
        Result<RecipeEntity, String> addResult = recipeRepository.add(originalRecipe);
        assertInstanceOf(Result.Success.class, addResult, "Original recipe should be added successfully.");

        // Now update the recipe
        RecipeEntity recipeToUpdate = new RecipeEntity(
                ((Result.Success<RecipeEntity, String>) addResult).result().id(),
                "Banana Pancakes",
                "Fluffy pancakes.",
                new ArrayList<RecipeIngredientEntity>(),
                new CategoryEntity(1, "Breakfast","Black"),
                1,
                "Mix ingredients, cook on skillet.",
                2,
                15,
                LocalDateTime.now()
        );
        Result<RecipeEntity, String> updateResult = recipeRepository.update(recipeToUpdate);
        assertInstanceOf(Result.Success.class, updateResult, "Recipe should be updated successfully.");

        Result<RecipeEntity, String> retrievedRecipe = recipeRepository.getById(((Result.Success<RecipeEntity, String>) addResult).result().id());
        assertInstanceOf(Result.Success.class, retrievedRecipe, "Recipe should be retrievable after update.");
        assertEquals("Banana Pancakes", ((Result.Success<RecipeEntity, String>) retrievedRecipe).result().name(), "Updated name should match.");
    }

    @Test
    public void testDeleteRecipe() {
        // Add a recipe first
        RecipeEntity recipe = new RecipeEntity(
                "Caesar Salad",
                "Classic salad with Caesar dressing.",
                new ArrayList<>(),
                category,
                1,
                "Toss salad ingredients together.",
                2,
                10,
                LocalDateTime.now()
        );
        Result<RecipeEntity, String> addResult = recipeRepository.add(recipe);
        assertInstanceOf(Result.Success.class, addResult, "Recipe should be added successfully.");

        // Now delete the recipe
        Result<Void, String> deleteResult = recipeRepository.delete(((Result.Success<RecipeEntity, String>) addResult).result().id());
        assertInstanceOf(Result.Success.class, deleteResult, "Recipe should be deleted successfully.");

        // Try to retrieve the deleted recipe
        Result<RecipeEntity, String> retrievedAfterDelete = recipeRepository.getById(((Result.Success<RecipeEntity, String>) addResult).result().id());
        assertInstanceOf(Result.Error.class, retrievedAfterDelete, "Retrieving deleted recipe should fail.");
    }

    @Test
    public void testGetAllRecipes() {
        // Add a couple of recipes
        RecipeEntity recipe1 = new RecipeEntity(
                "Tomato Soup",
                "Delicious tomato soup.",
                new ArrayList<>(),
                category,
                category.id(),
                "Boil tomatoes and blend.",
                4,
                20,
                LocalDateTime.now()
        );
        recipeRepository.add(recipe1);

        RecipeEntity recipe2 = new RecipeEntity(
                "Chocolate Cake",
                "Rich chocolate cake.",
                new ArrayList<>(),
                category,
                category.id(),
                "Mix and bake ingredients.",
                8,
                60,
                LocalDateTime.now()
        );
        recipeRepository.add(recipe2);

        // Retrieve all recipes
        Result<List<RecipeEntity>, String> allRecipesResult = recipeRepository.getAll();
        assertInstanceOf(Result.Success.class, allRecipesResult, "Should retrieve all recipes successfully.");
        assertEquals(2, ((Result.Success<List<RecipeEntity>, String>) allRecipesResult).result().size(), "Should return two recipes.");
    }

    @Test
    public void testGetRecipeByIdNotFound() {
        Result<RecipeEntity, String> result = recipeRepository.getById(999); // Non-existent ID
        assertInstanceOf(Result.Error.class, result, "Retrieving non-existent recipe should fail.");
    }
}
