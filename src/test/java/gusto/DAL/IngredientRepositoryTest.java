package gusto.DAL.repository;

import gusto.APP.config.ConfigLoader;
import gusto.DAL.database.H2DbContext;
import gusto.DAL.database.interfaces.DbContext;
import gusto.DAL.entities.IngredientEntity;
import gusto.DAL.repository.interfaces.IngredientRepository;
import com.github.sviperll.result4j.Result;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class IngredientRepositoryTest {

    private DbContext dbContext;
    private IngredientRepository ingredientRepository;

    @BeforeEach
    public void setUp() {
        dbContext = new H2DbContext(ConfigLoader.getDatabaseConfig());
        ingredientRepository = new IngredientRepositoryImpl(dbContext);
        dbContext.cleanDatabase();
    }

    @AfterEach
    public void tearDown() {
        dbContext.dropAllTables();
    }

    @Test
    public void testAddAndGetById() {
        IngredientEntity ingredient = new IngredientEntity("Sugar", 387);

        // Add ingredient
        Result<IngredientEntity, String> addResult = ingredientRepository.add(ingredient);
        assertTrue(addResult instanceof Result.Success<IngredientEntity, String>,
                "Ingredient should be added successfully.");

        IngredientEntity addedIngredient = ((Result.Success<IngredientEntity, String>) addResult).result();

        // Verify added ingredient by ID
        Result<IngredientEntity, String> getByIdResult = ingredientRepository.getById(addedIngredient.id());
        assertTrue(getByIdResult instanceof Result.Success<IngredientEntity, String>,
                "Ingredient should be retrieved successfully.");
        IngredientEntity retrievedIngredient = ((Result.Success<IngredientEntity, String>) getByIdResult).result();

        assertEquals(addedIngredient, retrievedIngredient, "Retrieved ingredient should match added ingredient.");
    }

    @Test
    public void testUpdate() {
        IngredientEntity ingredient = new IngredientEntity("Salt", 0);

        // Add ingredient
        Result<IngredientEntity, String> addResult = ingredientRepository.add(ingredient);
        assertTrue(addResult instanceof Result.Success<IngredientEntity, String>,
                "Ingredient should be added successfully.");
        IngredientEntity addedIngredient = ((Result.Success<IngredientEntity, String>) addResult).result();

        // Update ingredient
        IngredientEntity updatedIngredient = new IngredientEntity(addedIngredient.id(), "Sea Salt", 0);
        Result<IngredientEntity, String> updateResult = ingredientRepository.update(updatedIngredient);
        assertTrue(updateResult instanceof Result.Success<IngredientEntity, String>,
                "Ingredient should be updated successfully.");

        // Verify updated ingredient
        Result<IngredientEntity, String> getByIdResult = ingredientRepository.getById(addedIngredient.id());
        assertTrue(getByIdResult instanceof Result.Success<IngredientEntity, String>,
                "Updated ingredient should be retrieved successfully.");
        IngredientEntity retrievedIngredient = ((Result.Success<IngredientEntity, String>) getByIdResult).result();

        assertEquals(updatedIngredient.name(), retrievedIngredient.name(), "Updated ingredient name should match.");
        assertEquals(updatedIngredient.kcal(), retrievedIngredient.kcal(), "Updated ingredient kcal should match.");
    }

    @Test
    public void testDelete() {
        IngredientEntity ingredient = new IngredientEntity("Butter", 717);

        // Add ingredient
        Result<IngredientEntity, String> addResult = ingredientRepository.add(ingredient);
        assertTrue(addResult instanceof Result.Success<IngredientEntity, String>,
                "Ingredient should be added successfully.");
        IngredientEntity addedIngredient = ((Result.Success<IngredientEntity, String>) addResult).result();

        // Delete ingredient
        Result<Void, String> deleteResult = ingredientRepository.delete(addedIngredient.id());
        assertTrue(deleteResult instanceof Result.Success<Void, String>,
                "Ingredient should be deleted successfully.");

        // Verify ingredient has been deleted
        Result<IngredientEntity, String> getByIdResult = ingredientRepository.getById(addedIngredient.id());
        assertTrue(getByIdResult instanceof Result.Error<IngredientEntity, String>,
                "Deleted ingredient should not be retrievable.");
    }

    @Test
    public void testGetAll() {
        IngredientEntity ingredient1 = new IngredientEntity("Tomato", 18);
        IngredientEntity ingredient2 = new IngredientEntity("Cheese", 402);

        // Add ingredients
        ingredientRepository.add(ingredient1);
        ingredientRepository.add(ingredient2);

        // Retrieve all ingredients
        Result<List<IngredientEntity>, String> allIngredientsResult = ingredientRepository.getAll();
        assertTrue(allIngredientsResult instanceof Result.Success<List<IngredientEntity>, String>,
                "All ingredients should be retrieved successfully.");

        List<IngredientEntity> ingredients = ((Result.Success<List<IngredientEntity>, String>) allIngredientsResult).result();
        assertEquals(2, ingredients.size(), "There should be two ingredients.");
    }
}
