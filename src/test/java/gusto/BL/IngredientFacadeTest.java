package gusto.BL;

import com.github.sviperll.result4j.Result;
import gusto.AppContext;
import gusto.BL.facades.interfaces.IIngredientFacade;
import gusto.BL.models.IngredientModel;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class IngredientFacadeTest extends BLTestsBase {

    private final IIngredientFacade ingredientFacade;

    IngredientFacadeTest() {
        ingredientFacade = AppContext.getContext().getBean(IIngredientFacade.class);
    }

    @AfterEach
    public void tearDown() {
        dropDatabase();
    }

    @Test
    public void testAddIngredient() {
        // Arrange
        IngredientModel newIngredient = new IngredientModel("Test Ingredient", 150);

        // Act
        var savedResult = ingredientFacade.save(newIngredient);

        // Assert
        assertInstanceOf(Result.Success.class, savedResult);
        IngredientModel savedIngredient = ((Result.Success<IngredientModel, List<String>>) savedResult).result();
        assertNotNull(savedIngredient);
        assertEquals("Test Ingredient", savedIngredient.name());
        assertEquals(150, savedIngredient.kcal());
        assertNotEquals(0, savedIngredient.id());
    }

    @Test
    public void testGetIngredient() {
        // Arrange
        IngredientModel newIngredient = new IngredientModel("Another Ingredient", 200);
        var savedResult = ingredientFacade.save(newIngredient);
        assertInstanceOf(Result.Success.class, savedResult);
        IngredientModel savedIngredient = ((Result.Success<IngredientModel, List<String>>) savedResult).result();

        // Act
        var retrievedResult = ingredientFacade.get(savedIngredient.id());

        // Assert
        assertInstanceOf(Result.Success.class, retrievedResult);
        IngredientModel retrievedIngredient = ((Result.Success<IngredientModel, String>) retrievedResult).result();
        assertNotNull(retrievedIngredient);
        assertEquals(savedIngredient.id(), retrievedIngredient.id());
        assertEquals("Another Ingredient", retrievedIngredient.name());
        assertEquals(200, retrievedIngredient.kcal());
    }

    @Test
    public void testGetNonExistentIngredient() {
        // Act
        var result = ingredientFacade.get(999);

        // Assert
        assertInstanceOf(Result.Error.class, result);
    }

    @Test
    public void testGetAllIngredients() {
        // Arrange
        IngredientModel ingredient1 = new IngredientModel("Ingredient One", 100);
        IngredientModel ingredient2 = new IngredientModel("Ingredient Two", 200);
        ingredientFacade.save(ingredient1);
        ingredientFacade.save(ingredient2);

        // Act
        var allResult = ingredientFacade.getAll();

        // Assert
        assertInstanceOf(Result.Success.class, allResult);
        var allIngredients = ((Result.Success<List<IngredientModel>, String>) allResult).result();
        assertNotNull(allIngredients);
        assertTrue(allIngredients.size() >= 2);
    }

    @Test
    public void testDeleteIngredient() {
        // Arrange
        IngredientModel newIngredient = new IngredientModel("To Be Deleted", 120);
        var savedResult = ingredientFacade.save(newIngredient);
        assertInstanceOf(Result.Success.class, savedResult);
        IngredientModel savedIngredient = ((Result.Success<IngredientModel, List<String>>) savedResult).result();

        // Act
        var deleteResult = ingredientFacade.delete(savedIngredient.id());

        // Assert
        assertInstanceOf(Result.Success.class, deleteResult);
        assertNull(((Result.Success<Void, String>) deleteResult).result());

        var retrievedResult = ingredientFacade.get(savedIngredient.id());
        assertInstanceOf(Result.Error.class, retrievedResult);
    }

    @Test
    public void testDeleteNonExistentIngredient() {
        // Act & Assert
        assertDoesNotThrow(() -> {
            var result = ingredientFacade.delete(999);
            assertInstanceOf(Result.Error.class, result);
        });
    }

    @Test
    public void testAddIngredientWithEmptyName() {
        // Arrange
        IngredientModel newIngredient = new IngredientModel("", 100);

        // Act
        var savedResult = ingredientFacade.save(newIngredient);

        // Assert
        assertInstanceOf(Result.Error.class, savedResult);
        assertFalse(((Result.Error<IngredientModel, List<String>>) savedResult).error().isEmpty());
    }

    @Test
    public void testAddIngredientWithNullName() {
        // Arrange
        IngredientModel newIngredient = new IngredientModel(null, 100);

        // Act
        var savedResult = ingredientFacade.save(newIngredient);

        // Assert
        assertInstanceOf(Result.Error.class, savedResult);
        assertFalse(((Result.Error<IngredientModel, List<String>>) savedResult).error().isEmpty());
    }

    @Test
    public void testAddIngredientWithZeroKcal() {
        // Arrange
        IngredientModel newIngredient = new IngredientModel("Zero Kcal Ingredient", 0);

        // Act
        var savedResult = ingredientFacade.save(newIngredient);

        // Assert
        assertInstanceOf(Result.Error.class, savedResult);
        assertFalse(((Result.Error<IngredientModel, List<String>>) savedResult).error().isEmpty());
    }

    @Test
    public void testUpdateIngredient() {
        // Arrange
        IngredientModel originalIngredient = new IngredientModel("Original Ingredient", 150);
        var savedResult = ingredientFacade.save(originalIngredient);
        assertInstanceOf(Result.Success.class, savedResult);
        IngredientModel savedIngredient = ((Result.Success<IngredientModel, List<String>>) savedResult).result();

        // Act
        IngredientModel updatedIngredient = new IngredientModel(savedIngredient.id(), "Updated Ingredient", 180);
        var updateResult = ingredientFacade.update(updatedIngredient);

        // Assert
        assertInstanceOf(Result.Success.class, updateResult);
        IngredientModel result = ((Result.Success<IngredientModel, List<String>>) updateResult).result();
        assertNotNull(result);
        assertEquals("Updated Ingredient", result.name());
        assertEquals(180, result.kcal());
    }

    @Test
    public void testGetAllWhenEmpty() {
        // Act
        var allResult = ingredientFacade.getAll();

        // Assert
        assertInstanceOf(Result.Success.class, allResult);
        var allIngredients = ((Result.Success<List<IngredientModel>, String>) allResult).result();
        assertNotNull(allIngredients);
        assertTrue(allIngredients.isEmpty());
    }

    @Test
    public void testAddIngredientWithSpecialCharactersInName() {
        // Arrange
        IngredientModel specialIngredient = new IngredientModel("Special@#Ingredient!", 120);

        // Act
        var savedResult = ingredientFacade.save(specialIngredient);

        // Assert
        assertInstanceOf(Result.Success.class, savedResult);
        IngredientModel savedIngredient = ((Result.Success<IngredientModel, List<String>>) savedResult).result();
        assertNotNull(savedIngredient);
        assertEquals("Special@#Ingredient!", savedIngredient.name());
        assertEquals(120, savedIngredient.kcal());
    }
}

