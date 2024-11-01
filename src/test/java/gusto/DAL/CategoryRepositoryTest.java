package gusto.DAL;

import com.github.sviperll.result4j.Result;
import gusto.APP.config.ConfigLoader;
import gusto.BL.models.CategoryModel;
import gusto.DAL.database.H2DbContext;
import gusto.DAL.database.interfaces.DbContext;
import gusto.DAL.entities.CategoryEntity;
import gusto.DAL.repository.CategoryRepositoryImpl;
import gusto.DAL.repository.interfaces.CategoryRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.stereotype.Component;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

@Component
public class CategoryRepositoryTest {

    @Autowired
    private DbContext dbContext;
    @Autowired
    private CategoryRepository categoryRepository;

    @BeforeEach
    public void setUp() {
        dbContext = new H2DbContext(new ConfigLoader());
        categoryRepository = new CategoryRepositoryImpl(dbContext);
        dbContext.cleanDatabase();
    }

    @AfterEach
    public void tearDown() {
        dbContext.dropAllTables();
    }

    @Test
    public void testAddCategory() {
        // Arrange
        CategoryEntity newCategory = new CategoryEntity("Test Category", "Blue");

        // Act
        var result = categoryRepository.add(newCategory);

        // Assert
        assertInstanceOf(Result.Success.class, result);
        var successResult = (Result.Success<CategoryEntity, String>) result;
        assertNotNull(successResult.result());
        assertEquals("Test Category", successResult.result().name());
        assertEquals("Blue", successResult.result().color());
        assertNotEquals(0, successResult.result().id()); // Ensure that an ID is generated*/
    }

    @Test
    public void testGetCategoryById() {
        // Arrange
        CategoryEntity newCategory = new CategoryEntity("Test Category", "Blue");
        var addResult = categoryRepository.add(newCategory);
        assertInstanceOf(Result.Success.class, addResult);
        int categoryId = ((Result.Success<CategoryEntity, String>) addResult).result().id();

        // Act
        var getResult = categoryRepository.getById(categoryId);

        // Assert
        assertInstanceOf(Result.Success.class, getResult);
        var successResult = (Result.Success<CategoryEntity, String>) getResult;
        assertEquals("Test Category", successResult.result().name());
        assertEquals("Blue", successResult.result().color());
    }

    @Test
    public void testUpdateCategory() {
        // Arrange
        CategoryEntity newCategory = new CategoryEntity("Test Category", "Blue");
        var addResult = categoryRepository.add(newCategory);
        assertInstanceOf(Result.Success.class, addResult);
        int categoryId = ((Result.Success<CategoryEntity, String>) addResult).result().id();

        // Update
        CategoryEntity updatedCategory = new CategoryEntity(categoryId, "Updated Category", "Red");

        // Act
        var updateResult = categoryRepository.update(updatedCategory);

        // Assert
        assertInstanceOf(Result.Success.class, updateResult);

        // Verify the update
        var getResult = categoryRepository.getById(categoryId);
        assertInstanceOf(Result.Success.class, getResult);
        var successResult = (Result.Success<CategoryEntity, String>) getResult;
        assertEquals("Updated Category", successResult.result().name());
        assertEquals("Red", successResult.result().color());
    }

    @Test
    public void testDeleteCategory() {
        // Arrange
        CategoryEntity newCategory = new CategoryEntity("Test Category", "Blue");
        var addResult = categoryRepository.add(newCategory);
        assertInstanceOf(Result.Success.class, addResult);
        int categoryId = ((Result.Success<CategoryEntity, String>) addResult).result().id();

        // Act
        var deleteResult = categoryRepository.delete(categoryId);

        // Assert
        assertInstanceOf(Result.Success.class, deleteResult);

        // Verify deletion
        var getResult = categoryRepository.getById(categoryId);
        assertInstanceOf(Result.Error.class, getResult);
    }

    @Test
    public void testGetAllCategories() {
        // Arrange
        CategoryEntity category1 = new CategoryEntity("Category 1", "Color 1");
        CategoryEntity category2 = new CategoryEntity("Category 2", "Color 2");
        categoryRepository.add(category1);
        categoryRepository.add(category2);

        // Act
        var allCategoriesResult = categoryRepository.getAll();

        // Assert
        assertInstanceOf(Result.Success.class, allCategoriesResult);
        List<CategoryEntity> categories = ((Result.Success<List<CategoryEntity>, String>) allCategoriesResult).result();
        assertEquals(2, categories.size());
        assertTrue(categories.stream().anyMatch(c -> c.name().equals("Category 1")));
        assertTrue(categories.stream().anyMatch(c -> c.name().equals("Category 2")));
    }
}