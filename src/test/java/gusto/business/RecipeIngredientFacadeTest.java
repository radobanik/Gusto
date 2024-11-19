package gusto.business;

import com.github.sviperll.result4j.Result;
import gusto.AppContext;
import gusto.business.facades.interfaces.*;
import gusto.business.models.*;
import gusto.common.enums.BaseUnit;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class RecipeIngredientFacadeTest extends BLTestsBase {

    private final IRecipeIngredientFacade recipeIngredientFacade;

    private final CategoryModel sampleCategory;
    private final RecipeDetailModel sampleRecipeDetailModel;
    private final RecipeListModel sampleRecipeListModel;
    private final IngredientModel sampleIngredient;
    private final UnitModel sampleUnit;

    public RecipeIngredientFacadeTest() {
        recipeIngredientFacade = AppContext.getContext().getBean(IRecipeIngredientFacade.class);
        sampleCategory = addSampleCategory();
        var sampleRecipes = addSampleRecipe();
        sampleRecipeDetailModel = sampleRecipes.getKey();
        sampleRecipeListModel = sampleRecipes.getValue();
        sampleIngredient = addSampleIngredient();
        sampleUnit = addSampleUnit();
    }

    @BeforeEach
    public void setUp() {
        cleanDatabase();
        addSampleCategory();
        addSampleRecipe();
        addSampleIngredient();
        addSampleUnit();
    }

    @AfterEach
    public void tearDown() {
        dropDatabase();
    }

    private CategoryModel addSampleCategory() {
        var categoryModel = new CategoryModel("Koláče", "#FFFFFF");
        var result = AppContext.getContext().getBean(ICategoryFacade.class).save(categoryModel);
        assertInstanceOf(Result.Success.class, result);
        return ((Result.Success<CategoryModel, List<String>>) result).result();
    }

    private Map.Entry<RecipeDetailModel, RecipeListModel> addSampleRecipe() {
        var recipe = new RecipeDetailModel("Buchty", "Buchty popis", new ArrayList<>(), sampleCategory, sampleCategory.id(), "Variť 5 minút", 5, 5, LocalDateTime.now());
        var result = AppContext.getContext().getBean(IRecipeFacade.class).save(recipe);
        assertInstanceOf(Result.Success.class, result);

        var resultRecipe = ((Result.Success<RecipeDetailModel, List<String>>) result).result();
        return new AbstractMap.SimpleEntry<>(resultRecipe, new RecipeListModel(resultRecipe.id(), resultRecipe.name(), resultRecipe.category(), resultRecipe.description(), resultRecipe.portions(), resultRecipe.preparationTime()));
    }

    private IngredientModel addSampleIngredient() {
        var ingredient = new IngredientModel("Sample Ingredient", 5);
        var result = AppContext.getContext().getBean(IIngredientFacade.class).save(ingredient);
        assertInstanceOf(Result.Success.class, result);
        return ((Result.Success<IngredientModel, List<String>>) result).result();
    }

    private UnitModel addSampleUnit() {
        var unit = new UnitModel("Sample Unit", BaseUnit.GRAM, 1.0, true);
        var result = AppContext.getContext().getBean(IUnitFacade.class).save(unit);
        assertInstanceOf(Result.Success.class, result);
        return ((Result.Success<UnitModel, List<String>>) result).result();
    }

    @Test
    public void testAddRecipeIngredient() {
        // Arrange
        var recipeIngredient = new RecipeIngredientModel(sampleIngredient, sampleIngredient.id(), sampleRecipeListModel, sampleRecipeDetailModel.id(), 100.0, sampleUnit, sampleUnit.id());

        // Act
        var saveResult = recipeIngredientFacade.save(recipeIngredient);

        // Assert
        assertInstanceOf(Result.Success.class, saveResult);
        var savedIngredient = ((Result.Success<RecipeIngredientModel, List<String>>) saveResult).result();
        assertNotNull(savedIngredient);
        assertEquals(100.0, savedIngredient.quantity());
        assertEquals(sampleIngredient.id(), savedIngredient.ingredientId());
        assertEquals(sampleRecipeDetailModel.id(), savedIngredient.recipeId());
    }

    @Test
    public void testGetRecipeIngredient() {
        // Arrange
        var recipeIngredient = new RecipeIngredientModel(sampleIngredient, sampleIngredient.id(), sampleRecipeListModel, sampleRecipeDetailModel.id(), 100.0, sampleUnit, sampleUnit.id());
        var saveResult = recipeIngredientFacade.save(recipeIngredient);
        var savedIngredient = ((Result.Success<RecipeIngredientModel, List<String>>) saveResult).result();

        // Act
        var getResult = recipeIngredientFacade.get(savedIngredient.id());

        // Assert
        assertInstanceOf(Result.Success.class, getResult);
        var retrievedIngredient = ((Result.Success<RecipeIngredientModel, String>) getResult).result();
        assertEquals(savedIngredient.id(), retrievedIngredient.id());
        assertEquals(savedIngredient.quantity(), retrievedIngredient.quantity());
    }

    @Test
    public void testGetNonExistentRecipeIngredient() {
        // Act
        var result = recipeIngredientFacade.get(999);

        // Assert
        assertInstanceOf(Result.Error.class, result);
    }

    @Test
    public void testUpdateRecipeIngredient() {
        // Arrange
        var recipeIngredient = new RecipeIngredientModel(sampleIngredient, sampleIngredient.id(), sampleRecipeListModel, sampleRecipeDetailModel.id(), 100.0, sampleUnit, sampleUnit.id());
        var saveResult = recipeIngredientFacade.save(recipeIngredient);
        var savedIngredient = ((Result.Success<RecipeIngredientModel, List<String>>) saveResult).result();

        // Act
        var updatedIngredient = new RecipeIngredientModel(savedIngredient.id(), sampleIngredient, sampleIngredient.id(), sampleRecipeListModel, sampleRecipeDetailModel.id(), 200.0, sampleUnit, sampleUnit.id());
        var updateResult = recipeIngredientFacade.update(updatedIngredient);

        // Assert
        assertInstanceOf(Result.Success.class, updateResult);
        var updatedIngredientResult = ((Result.Success<RecipeIngredientModel, List<String>>) updateResult).result();
        assertEquals(200.0, updatedIngredientResult.quantity());
    }

    @Test
    public void testDeleteRecipeIngredient() {
        // Arrange
        var recipeIngredient = new RecipeIngredientModel(sampleIngredient, sampleIngredient.id(), sampleRecipeListModel, sampleRecipeDetailModel.id(), 100.0, sampleUnit, sampleUnit.id());
        var saveResult = recipeIngredientFacade.save(recipeIngredient);
        var savedIngredient = ((Result.Success<RecipeIngredientModel, List<String>>) saveResult).result();

        // Act
        var deleteResult = recipeIngredientFacade.delete(savedIngredient.id());

        // Assert
        assertInstanceOf(Result.Success.class, deleteResult);
        var getResult = recipeIngredientFacade.get(savedIngredient.id());
        assertInstanceOf(Result.Error.class, getResult);
    }

    @Test
    public void testAddInvalidRecipeIngredient() {
        // Arrange
        var invalidIngredient = new RecipeIngredientModel(sampleIngredient, sampleIngredient.id(), sampleRecipeListModel, sampleRecipeDetailModel.id(), -100.0, sampleUnit, sampleUnit.id());

        // Act
        var saveResult = recipeIngredientFacade.save(invalidIngredient);

        // Assert
        assertInstanceOf(Result.Error.class, saveResult);
        assertFalse(((Result.Error<RecipeIngredientModel, List<String>>) saveResult).error().isEmpty());
    }

    @Test
    public void testGetAllRecipeIngredients() {
        // Arrange
        var ingredient1 = new RecipeIngredientModel(sampleIngredient, sampleIngredient.id(), sampleRecipeListModel, sampleRecipeDetailModel.id(), 50.0, sampleUnit, sampleUnit.id());
        var ingredient2 = new RecipeIngredientModel(sampleIngredient, sampleIngredient.id(), sampleRecipeListModel, sampleRecipeDetailModel.id(), 100.0, sampleUnit, sampleUnit.id());
        recipeIngredientFacade.save(ingredient1);
        recipeIngredientFacade.save(ingredient2);

        // Act
        var getAllResult = recipeIngredientFacade.getAll();

        // Assert
        assertInstanceOf(Result.Success.class, getAllResult);
        var allIngredients = ((Result.Success<List<RecipeIngredientModel>, String>) getAllResult).result();
        assertTrue(allIngredients.size() >= 2);
    }

    @Test
    public void testGetAllWhenEmpty() {
        // Act
        var getAllResult = recipeIngredientFacade.getAll();

        // Assert
        assertInstanceOf(Result.Success.class, getAllResult);
        var allIngredients = ((Result.Success<List<RecipeIngredientModel>, String>) getAllResult).result();
        assertNotNull(allIngredients);
        assertTrue(allIngredients.isEmpty());
    }
}
