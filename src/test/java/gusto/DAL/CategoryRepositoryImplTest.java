package gusto.DAL;

import gusto.APP.config.ConfigLoader;
import gusto.DAL.database.H2DbContext;
import gusto.DAL.database.interfaces.DbContext;
import gusto.DAL.entities.CategoryEntity;
import gusto.DAL.repository.CategoryRepositoryImpl;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class CategoryRepositoryImplTest {

    private DbContext dbContext;
    private CategoryRepositoryImpl categoryRepository;

    @BeforeEach
    public void setUp() {
        dbContext = new H2DbContext(ConfigLoader.getDatabaseConfig());
        categoryRepository = new CategoryRepositoryImpl(dbContext);
        dbContext.cleanDatabase();
    }

    @AfterEach
    public void tearDown() {
        dbContext.dropAllTables();
    }

    @Test
    public void testAddAndGetById() {
        CategoryEntity category = new CategoryEntity("Fruits", "Yellow");
        categoryRepository.add(category);

        CategoryEntity retrievedCategory = categoryRepository.getById(1);
        assertNotNull(retrievedCategory);
        assertEquals("Fruits", retrievedCategory.name());
        assertEquals("Yellow", retrievedCategory.color());
    }

    @Test
    public void testUpdate() {
        CategoryEntity category = new CategoryEntity("Vegetables", "Green");
        categoryRepository.add(category);

        category = categoryRepository.getById(1);
        CategoryEntity updatedCategory = new CategoryEntity(category.id(), "Vegetables", "Dark Green");
        categoryRepository.update(updatedCategory);

        CategoryEntity retrievedCategory = categoryRepository.getById(1);
        assertNotNull(retrievedCategory);
        assertEquals("Vegetables", retrievedCategory.name());
        assertEquals("Dark Green", retrievedCategory.color());
    }

    @Test
    public void testDelete() {
        CategoryEntity category = new CategoryEntity("Dairy", "White");
        categoryRepository.add(category);

        CategoryEntity retrievedCategory = categoryRepository.getById(1);
        assertNotNull(retrievedCategory);

        categoryRepository.delete(1);

        retrievedCategory = categoryRepository.getById(1);
        assertNull(retrievedCategory);
    }

    @Test
    public void testGetAll() {
        categoryRepository.add(new CategoryEntity("Meat", "Red"));
        categoryRepository.add(new CategoryEntity("Grains", "Brown"));

        List<CategoryEntity> categories = categoryRepository.getAll();
        assertEquals(2, categories.size());
        assertTrue(categories.stream().anyMatch(c -> "Meat".equals(c.name())));
        assertTrue(categories.stream().anyMatch(c -> "Grains".equals(c.name())));
    }

    @Test
    public void testGetByColor() {
        categoryRepository.add(new CategoryEntity("Orange", "Orange"));
        categoryRepository.add(new CategoryEntity("Banana", "Yellow"));
        categoryRepository.add(new CategoryEntity("Broccoli", "Green"));

        List<CategoryEntity> yellowCategories = categoryRepository.getByColor("Yellow");
        assertEquals(1, yellowCategories.size());
        assertEquals("Banana", yellowCategories.get(0).name());
    }

    @Test
    public void testGetByName() {
        categoryRepository.add(new CategoryEntity("Berry", "Red"));
        categoryRepository.add(new CategoryEntity("Blueberry", "Blue"));

        List<CategoryEntity> redCategories = categoryRepository.getByName("Berry");
        assertEquals(1, redCategories.size());
        assertEquals("Berry", redCategories.get(0).name());
    }
}
