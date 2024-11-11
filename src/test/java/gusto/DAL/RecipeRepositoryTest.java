package gusto.DAL;

import com.github.sviperll.result4j.Result;
import gusto.AppContext;
import gusto.DAL.entities.CategoryEntity;
import gusto.DAL.entities.RecipeEntity;
import gusto.DAL.repository.CategoryRepositoryImpl;
import gusto.DAL.repository.interfaces.RecipeRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

public class RecipeRepositoryTest extends DALTestsBase {

    private final RecipeRepository recipeRepository;
    private final CategoryEntity category = new CategoryEntity(1, "Main Course", "Black");

    RecipeRepositoryTest() {
        recipeRepository = AppContext.getContext().getBean(RecipeRepository.class);
    }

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
        new CategoryRepositoryImpl(dbContext).add(category);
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

        var result = recipeRepository.add(recipe);
        assertInstanceOf(Result.Success.class, result, "Recipe should be added successfully.");
    }

    @Test
    public void testUpdateRecipe() {
        // First add a recipe to update
        var originalRecipe = new RecipeEntity(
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
        var addResult = recipeRepository.add(originalRecipe);
        assertInstanceOf(Result.Success.class, addResult, "Original recipe should be added successfully.");

        // Now update the recipe
        var recipeToUpdate = new RecipeEntity(
                ((Result.Success<RecipeEntity, String>) addResult).result().id(),
                "Banana Pancakes",
                "Fluffy pancakes.",
                new ArrayList<>(),
                new CategoryEntity(1, "Breakfast", "Black"),
                1,
                "Mix ingredients, cook on skillet.",
                2,
                15,
                LocalDateTime.now()
        );
        var updateResult = recipeRepository.update(recipeToUpdate);
        assertInstanceOf(Result.Success.class, updateResult, "Recipe should be updated successfully.");

        var retrievedRecipe = recipeRepository.getById(((Result.Success<RecipeEntity, String>) addResult).result().id());
        assertInstanceOf(Result.Success.class, retrievedRecipe, "Recipe should be retrievable after update.");
        assertEquals("Banana Pancakes", ((Result.Success<RecipeEntity, String>) retrievedRecipe).result().name(), "Updated name should match.");
    }

    @Test
    public void testDeleteRecipe() {
        // Add a recipe first
        var recipe = new RecipeEntity(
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
        var addResult = recipeRepository.add(recipe);
        assertInstanceOf(Result.Success.class, addResult, "Recipe should be added successfully.");

        // Now delete the recipe
        var deleteResult = recipeRepository.delete(((Result.Success<RecipeEntity, String>) addResult).result().id());
        assertInstanceOf(Result.Success.class, deleteResult, "Recipe should be deleted successfully.");

        // Try to retrieve the deleted recipe
        var retrievedAfterDelete = recipeRepository.getById(((Result.Success<RecipeEntity, String>) addResult).result().id());
        assertInstanceOf(Result.Error.class, retrievedAfterDelete, "Retrieving deleted recipe should fail.");
    }

    @Test
    public void testGetAllRecipes() {
        // Add a couple of recipes
        var recipe1 = new RecipeEntity(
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

        var recipe2 = new RecipeEntity(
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
        var allRecipesResult = recipeRepository.getAll();
        assertInstanceOf(Result.Success.class, allRecipesResult, "Should retrieve all recipes successfully.");
        assertEquals(2, ((Result.Success<List<RecipeEntity>, String>) allRecipesResult).result().size(), "Should return two recipes.");
    }

    @Test
    public void testGetRecipeByIdNotFound() {
        var result = recipeRepository.getById(999); // Non-existent ID
        assertInstanceOf(Result.Error.class, result, "Retrieving non-existent recipe should fail.");
    }
}
