package gusto.DAL;

import com.github.sviperll.result4j.Result;
import gusto.AppContext;
import gusto.DAL.entities.IngredientEntity;
import gusto.DAL.repository.interfaces.IngredientRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

public class IngredientRepositoryTest extends DALTestsBase {

    private final IngredientRepository ingredientRepository;

    IngredientRepositoryTest() {
        ingredientRepository = AppContext.getContext().getBean(IngredientRepository.class);
    }

    @BeforeEach
    public void setUp() {
        dbContext.cleanDatabase();
    }

    @AfterEach
    public void tearDown() {
        dbContext.dropAllTables();
    }

    @Test
    public void testAddAndGetById() {
        var ingredient = new IngredientEntity("Sugar", 387);

        // Add ingredient
        var addResult = ingredientRepository.add(ingredient);
        assertInstanceOf(Result.Success.class, addResult, "Ingredient should be added successfully.");

        var addedIngredient = ((Result.Success<IngredientEntity, String>) addResult).result();

        // Verify added ingredient by ID
        var getByIdResult = ingredientRepository.getById(addedIngredient.id());
        assertInstanceOf(Result.Success.class, getByIdResult, "Ingredient should be retrieved successfully.");
        var retrievedIngredient = ((Result.Success<IngredientEntity, String>) getByIdResult).result();

        assertEquals(addedIngredient, retrievedIngredient, "Retrieved ingredient should match added ingredient.");
    }

    @Test
    public void testUpdate() {
        var ingredient = new IngredientEntity("Salt", 0);

        // Add ingredient
        var addResult = ingredientRepository.add(ingredient);
        assertInstanceOf(Result.Success.class, addResult, "Ingredient should be added successfully.");
        var addedIngredient = ((Result.Success<IngredientEntity, String>) addResult).result();

        // Update ingredient
        var updatedIngredient = new IngredientEntity(addedIngredient.id(), "Sea Salt", 0);
        var updateResult = ingredientRepository.update(updatedIngredient);
        assertInstanceOf(Result.Success.class, updateResult, "Ingredient should be updated successfully.");

        // Verify updated ingredient
        var getByIdResult = ingredientRepository.getById(addedIngredient.id());
        assertInstanceOf(Result.Success.class, getByIdResult, "Updated ingredient should be retrieved successfully.");
        var retrievedIngredient = ((Result.Success<IngredientEntity, String>) getByIdResult).result();

        assertEquals(updatedIngredient.name(), retrievedIngredient.name(), "Updated ingredient name should match.");
        assertEquals(updatedIngredient.kcal(), retrievedIngredient.kcal(), "Updated ingredient kcal should match.");
    }

    @Test
    public void testDelete() {
        var ingredient = new IngredientEntity("Butter", 717);

        // Add ingredient
        var addResult = ingredientRepository.add(ingredient);
        assertInstanceOf(Result.Success.class, addResult, "Ingredient should be added successfully.");
        var addedIngredient = ((Result.Success<IngredientEntity, String>) addResult).result();

        // Delete ingredient
        var deleteResult = ingredientRepository.delete(addedIngredient.id());
        assertInstanceOf(Result.Success.class, deleteResult, "Ingredient should be deleted successfully.");

        // Verify ingredient has been deleted
        var getByIdResult = ingredientRepository.getById(addedIngredient.id());
        assertInstanceOf(Result.Error.class, getByIdResult, "Deleted ingredient should not be retrievable.");
    }

    @Test
    public void testGetAll() {
        var ingredient1 = new IngredientEntity("Tomato", 18);
        var ingredient2 = new IngredientEntity("Cheese", 402);

        // Add ingredients
        ingredientRepository.add(ingredient1);
        ingredientRepository.add(ingredient2);

        // Retrieve all ingredients
        var allIngredientsResult = ingredientRepository.getAll();
        assertInstanceOf(Result.Success.class, allIngredientsResult, "All ingredients should be retrieved successfully.");

        var ingredients = ((Result.Success<List<IngredientEntity>, String>) allIngredientsResult).result();
        assertEquals(2, ingredients.size(), "There should be two ingredients.");
    }
}
