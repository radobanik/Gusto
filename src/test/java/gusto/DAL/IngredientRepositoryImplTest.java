package gusto.DAL;

import gusto.APP.config.ConfigLoader;
import gusto.APP.config.DatabaseConfig;
import gusto.DAL.database.H2DbContext;
import gusto.DAL.database.interfaces.DbContext;
import gusto.DAL.entities.IngredientEntity;
import gusto.DAL.repository.IngredientRepositoryImpl;
import jdk.jfr.DataAmount;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class IngredientRepositoryImplTest {

    private DbContext dbContext;
    private IngredientRepositoryImpl ingredientRepository;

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
        IngredientEntity ingredient = new IngredientEntity("Tomato", 18);
        ingredientRepository.add(ingredient);

        IngredientEntity retrievedIngredient = ingredientRepository.getById(1);
        assertNotNull(retrievedIngredient);
        assertEquals("Tomato", retrievedIngredient.name());
        assertEquals(18, retrievedIngredient.kcal());
    }

    @Test
    public void testUpdate() {
        IngredientEntity ingredient = new IngredientEntity("Potato", 77);
        ingredientRepository.add(ingredient);

        ingredient = ingredientRepository.getById(1);
        IngredientEntity updatedIngredient = new IngredientEntity(ingredient.id(), "Potato", 80);
        ingredientRepository.update(updatedIngredient);

        IngredientEntity retrievedIngredient = ingredientRepository.getById(1);
        assertNotNull(retrievedIngredient);
        assertEquals("Potato", retrievedIngredient.name());
        assertEquals(80, retrievedIngredient.kcal());
    }

    @Test
    public void testDelete() {
        IngredientEntity ingredient = new IngredientEntity("Carrot", 41);
        ingredientRepository.add(ingredient);

        IngredientEntity retrievedIngredient = ingredientRepository.getById(1);
        assertNotNull(retrievedIngredient);

        ingredientRepository.delete(1);

        retrievedIngredient = ingredientRepository.getById(1);
        assertNull(retrievedIngredient);
    }

    @Test
    public void testGetAll() {
        ingredientRepository.add(new IngredientEntity("Onion", 40));
        ingredientRepository.add(new IngredientEntity("Garlic", 149));

        List<IngredientEntity> ingredients = ingredientRepository.getAll();
        assertEquals(2, ingredients.size());
        assertTrue(ingredients.stream().anyMatch(i -> "Onion".equals(i.name())));
        assertTrue(ingredients.stream().anyMatch(i -> "Garlic".equals(i.name())));
    }

    @Test
    public void testGetByName() {
        ingredientRepository.add(new IngredientEntity("Apple", 52));
        ingredientRepository.add(new IngredientEntity("Banana", 89));
        ingredientRepository.add(new IngredientEntity("Apple Pie", 250));

        List<IngredientEntity> appleIngredients = ingredientRepository.getByName("Apple");
        assertEquals(1, appleIngredients.size());
        assertEquals("Apple", appleIngredients.get(0).name());
    }
}
