package gusto.DAL;

import com.github.sviperll.result4j.Result;
import gusto.AppContext;
import gusto.DAL.entities.CategoryEntity;
import gusto.DAL.repository.interfaces.CategoryRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class CategoryRepositoryTest extends DALTestsBase {

    private final CategoryRepository categoryRepository;

    CategoryRepositoryTest() {
        categoryRepository = AppContext.getContext().getBean(CategoryRepository.class);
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
    public void testAddCategory() {
        // Arrange
        var newCategory = new CategoryEntity("Test Category", "Blue");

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
        var newCategory = new CategoryEntity("Test Category", "Blue");
        var addResult = categoryRepository.add(newCategory);
        assertInstanceOf(Result.Success.class, addResult);
        var categoryId = ((Result.Success<CategoryEntity, String>) addResult).result().id();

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
        var newCategory = new CategoryEntity("Test Category", "Blue");
        var addResult = categoryRepository.add(newCategory);
        assertInstanceOf(Result.Success.class, addResult);
        var categoryId = ((Result.Success<CategoryEntity, String>) addResult).result().id();

        // Update
        var updatedCategory = new CategoryEntity(categoryId, "Updated Category", "Red");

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
        var newCategory = new CategoryEntity("Test Category", "Blue");
        var addResult = categoryRepository.add(newCategory);
        assertInstanceOf(Result.Success.class, addResult);
        var categoryId = ((Result.Success<CategoryEntity, String>) addResult).result().id();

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
        var category1 = new CategoryEntity("Category 1", "Color 1");
        var category2 = new CategoryEntity("Category 2", "Color 2");
        categoryRepository.add(category1);
        categoryRepository.add(category2);

        // Act
        var allCategoriesResult = categoryRepository.getAll();

        // Assert
        assertInstanceOf(Result.Success.class, allCategoriesResult);
        var categories = ((Result.Success<List<CategoryEntity>, String>) allCategoriesResult).result();
        assertEquals(2, categories.size());
        assertTrue(categories.stream().anyMatch(c -> c.name().equals("Category 1")));
        assertTrue(categories.stream().anyMatch(c -> c.name().equals("Category 2")));
    }
}