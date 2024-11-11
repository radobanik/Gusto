package gusto.BL;

import com.github.sviperll.result4j.Result;
import gusto.AppContext;
import gusto.BL.facades.interfaces.ICategoryFacade;
import gusto.BL.facades.interfaces.IRecipeFacade;
import gusto.BL.models.CategoryModel;
import gusto.BL.models.RecipeDetailModel;
import gusto.BL.models.RecipeListModel;
import gusto.BL.models.UnitModel;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class RecipeFacadeTest extends BLTestsBase {

    private final IRecipeFacade recipeFacade;
    private final CategoryModel sampleCategory;
    private final RecipeDetailModel sampleRecipeDetailModel;
    private final RecipeListModel sampleRecipeListModel;

    RecipeFacadeTest() {
        recipeFacade = AppContext.getContext().getBean(IRecipeFacade.class);
        sampleCategory = addSampleCategory();
        var sampleRecipes = addSampleRecipe();
        sampleRecipeDetailModel = sampleRecipes.getKey();
        sampleRecipeListModel = sampleRecipes.getValue();
    }

    private Map.Entry<RecipeDetailModel, RecipeListModel> addSampleRecipe() {
        var recipeDetailModel = new RecipeDetailModel(
                "Sample Recipe",
                "Delicious sample recipe for testing",
                new ArrayList<>(),
                sampleCategory,
                sampleCategory.id(),
                "Sample instructions",
                4,
                30,
                LocalDateTime.now()
        );

        var result = recipeFacade.save(recipeDetailModel);

        assertInstanceOf(Result.Success.class, result);
        var savedRecipeDetailModel = ((Result.Success<RecipeDetailModel, List<String>>) result).result();


        var recipeListModel = new RecipeListModel(
                savedRecipeDetailModel.id(),
                savedRecipeDetailModel.name(),
                savedRecipeDetailModel.category(),
                savedRecipeDetailModel.description(),
                savedRecipeDetailModel.portions(),
                savedRecipeDetailModel.preparationTime()
        );

        return new AbstractMap.SimpleEntry<>(savedRecipeDetailModel, recipeListModel);
    }

    private CategoryModel addSampleCategory() {
        var categoryModel = new CategoryModel("Koláče", "#FFFFFF");
        var result = AppContext.getContext().getBean(ICategoryFacade.class).save(categoryModel);
        assertInstanceOf(Result.Success.class, result);
        return ((Result.Success<CategoryModel, List<String>>) result).result();
    }

    @AfterEach
    public void tearDown() {
        dropDatabase();
    }

    @Test
    public void testDeleteRecipeSuccess() {
        // Create a sample recipe
        var sampleRecipe = addSampleRecipe();

        var recipeId = sampleRecipe.getKey().id();

        // Perform delete
        var result = recipeFacade.delete(recipeId);

        // Assert success
        assertInstanceOf(Result.Success.class, result);
    }

    @Test
    public void testDeleteRecipeFailure() {
        // Try deleting a recipe with a non-existent ID
        var invalidId = 9999;

        var result = recipeFacade.delete(invalidId);

        // Assert error
        assertInstanceOf(Result.Error.class, result);
    }

    @Test
    public void testGetRecipeSuccess() {
        // Add a sample recipe
        var sampleRecipe = addSampleRecipe();
        var recipeId = sampleRecipe.getKey().id();

        // Retrieve the recipe
        var result = recipeFacade.get(recipeId);

        // Assert success
        assertInstanceOf(Result.Success.class, result);
        assertEquals(recipeId, ((Result.Success<RecipeDetailModel, String>) result).result().id());
    }

    @Test
    public void testGetRecipeNotFound() {
        // Try getting a recipe that does not exist
        var invalidId = 9999;

        var result = recipeFacade.get(invalidId);

        // Assert error
        assertInstanceOf(Result.Error.class, result);
    }

    @Test
    public void testGetAllRecipesSuccess() {
        // Add sample recipes
        addSampleRecipe();

        // Retrieve all recipes
        var result = recipeFacade.getAll();

        // Assert success
        assertInstanceOf(Result.Success.class, result);
        assertFalse(((Result.Success<List<RecipeListModel>, String>) result).result().isEmpty());
    }

    @Test
    public void testSaveRecipeSuccess() {
        // Create a valid RecipeDetailModel
        var recipeDetailModel = new RecipeDetailModel("Test Recipe", "Delicious test recipe", List.of(), null, 1, "Cook for 10 minutes", 4, 30, LocalDateTime.now());

        // Save the recipe
        var result = recipeFacade.save(recipeDetailModel);

        // Assert success
        assertInstanceOf(Result.Success.class, result);
        assertEquals("Test Recipe", ((Result.Success<RecipeDetailModel, List<String>>) result).result().name());
    }

    @Test
    public void testSaveRecipeValidationFailure() {
        // Create an invalid RecipeDetailModel (e.g., blank name)
        var invalidRecipeDetailModel = new RecipeDetailModel("", "Description", List.of(), null, 1, "Instructions", 4, 30, LocalDateTime.now());

        // Save the recipe
        var result = recipeFacade.save(invalidRecipeDetailModel);

        // Assert validation error
        assertInstanceOf(Result.Error.class, result);
    }

    @Test
    public void testUpdateRecipeSuccess() {
        // Create and save a recipe
        var sampleRecipe = addSampleRecipe();

        // Modify the recipe
        var updatedRecipe = new RecipeDetailModel(sampleRecipe.getKey().id(), "Updated Recipe", "Updated Description", List.of(), null, 1, "Updated Instructions", 4, 30, LocalDateTime.now());

        // Update the recipe
        var result = recipeFacade.update(updatedRecipe);

        // Assert success
        assertInstanceOf(Result.Success.class, result);
        assertEquals("Updated Recipe", ((Result.Success<RecipeDetailModel, List<String>>) result).result().name());
    }

    @Test
    public void testUpdateRecipeNotFound() {
        // Try updating a non-existent recipe
        var invalidRecipe = new RecipeDetailModel(9999, "Invalid Recipe", "Invalid Description", List.of(), null, 1, "Invalid Instructions", 4, 30, LocalDateTime.now());

        var result = recipeFacade.update(invalidRecipe);

        // Assert error
        assertInstanceOf(Result.Error.class, result);
    }
}
