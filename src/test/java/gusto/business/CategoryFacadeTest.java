package gusto.business;

import com.github.sviperll.result4j.Result;
import gusto.AppContext;
import gusto.business.facades.interfaces.ICategoryFacade;
import gusto.business.models.CategoryModel;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class CategoryFacadeTest extends BLTestsBase {

    private final ICategoryFacade categoryFacade;

    CategoryFacadeTest() {
        categoryFacade = AppContext.getContext().getBean(ICategoryFacade.class);
    }

    @BeforeEach
    public void setUp() {
        cleanDatabase();
    }

    @AfterEach
    public void tearDown() {
        dropDatabase();
    }

    @Test
    public void testAddCategory() {
        // Arrange
        var newCategory = new CategoryModel("Test Category", "#FFFFFF");

        // Act
        var savedResult = categoryFacade.save(newCategory);

        // Assert
        assertInstanceOf(Result.Success.class, savedResult);
        var savedCategory = ((Result.Success<CategoryModel, List<String>>) savedResult).result();
        assertNotNull(savedCategory);
        assertEquals("Test Category", savedCategory.name());
        assertEquals("#FFFFFF", savedCategory.color());
        assertNotEquals(0, savedCategory.id());
    }

    @Test
    public void testGetCategory() {
        // Arrange
        var newCategory = new CategoryModel("Another Category", "#FFFFFF");
        var savedResult = categoryFacade.save(newCategory);
        assertInstanceOf(Result.Success.class, savedResult);
        var savedCategory = ((Result.Success<CategoryModel, List<String>>) savedResult).result();

        // Act
        var retrievedResult = categoryFacade.get(savedCategory.id());

        // Assert
        assertInstanceOf(Result.Success.class, retrievedResult);
        var retrievedCategory = ((Result.Success<CategoryModel, String>) retrievedResult).result();
        assertNotNull(retrievedCategory);
        assertEquals(savedCategory.id(), retrievedCategory.id());
        assertEquals("Another Category", retrievedCategory.name());
        assertEquals("#FFFFFF", retrievedCategory.color());
    }

    @Test
    public void testGetNonExistentCategory() {
        // Act
        var result = categoryFacade.get(999);

        // Assert
        assertInstanceOf(Result.Error.class, result);
    }

    @Test
    public void testGetAllCategories() {
        // Arrange
        var category1 = new CategoryModel("Category One", "#FFFFFF");
        var category2 = new CategoryModel("Category Two", "#FFFFFF");
        categoryFacade.save(category1);
        categoryFacade.save(category2);

        // Act
        var allResult = categoryFacade.getAll();

        // Assert
        assertInstanceOf(Result.Success.class, allResult);
        var allCategories = ((Result.Success<List<CategoryModel>, String>) allResult).result();
        assertNotNull(allCategories);
        assertTrue(allCategories.size() >= 2);
    }

    @Test
    public void testDeleteCategory() {
        // Arrange
        var newCategory = new CategoryModel("To Be Deleted", "#FFFFFF");
        var savedResult = categoryFacade.save(newCategory);
        assertInstanceOf(Result.Success.class, savedResult);
        var savedCategory = ((Result.Success<CategoryModel, List<String>>) savedResult).result();

        // Act
        var deleteResult = categoryFacade.delete(savedCategory.id());

        // Assert
        assertInstanceOf(Result.Success.class, deleteResult);
        assertNull(((Result.Success<Void, String>) deleteResult).result());

        var retrievedResult = categoryFacade.get(savedCategory.id());
        assertInstanceOf(Result.Error.class, retrievedResult);
    }

    @Test
    public void testDeleteNonExistentCategory() {
        // Act & Assert
        assertDoesNotThrow(() -> {
            var result = categoryFacade.delete(999);
            assertInstanceOf(Result.Error.class, result);
        });
    }

    @Test
    public void testAddCategoryWithEmptyName() {
        // Arrange
        var newCategory = new CategoryModel("", "#FFFFFF");

        // Act
        var savedResult = categoryFacade.save(newCategory);

        // Assert
        assertInstanceOf(Result.Error.class, savedResult);
        assertFalse(((Result.Error<CategoryModel, List<String>>) savedResult).error().isEmpty());
    }

    @Test
    public void testAddCategoryWithNullName() {
        // Arrange
        var newCategory = new CategoryModel(null, "#FFFFFF");

        // Act
        var savedResult = categoryFacade.save(newCategory);

        // Assert
        assertInstanceOf(Result.Error.class, savedResult);
        assertFalse(((Result.Error<CategoryModel, List<String>>) savedResult).error().isEmpty());
    }

    @Test
    public void testAddCategoryWithNullColor() {
        // Arrange
        var newCategory = new CategoryModel("Test Category", null);

        // Act
        var savedResult = categoryFacade.save(newCategory);

        // Assert
        assertInstanceOf(Result.Error.class, savedResult);
        assertFalse(((Result.Error<CategoryModel, List<String>>) savedResult).error().isEmpty());
    }

    @Test
    public void testUpdateCategory() {
        // Arrange
        var originalCategory = new CategoryModel("Original Category", "#FFFFFF");
        var savedResult = categoryFacade.save(originalCategory);
        assertInstanceOf(Result.Success.class, savedResult);
        var savedCategory = ((Result.Success<CategoryModel, List<String>>) savedResult).result();

        // Act
        var updatedCategory = new CategoryModel(savedCategory.id(), "Updated Category", "#FFFFFA");
        var updateResult = categoryFacade.update(updatedCategory);

        // Assert
        assertInstanceOf(Result.Success.class, updateResult);
        var result = ((Result.Success<CategoryModel, List<String>>) updateResult).result();
        assertNotNull(result);
        assertEquals("Updated Category", result.name());
        assertEquals("#FFFFFA", result.color());
    }

    @Test
    public void testDeleteMultipleCategories() {
        // Arrange
        var saveResult1 = categoryFacade.save(new CategoryModel("Category 1", "#FFFFFF"));
        var saveResult2 = categoryFacade.save(new CategoryModel("Category 2", "#FFFFFF"));
        var category1 = ((Result.Success<CategoryModel, List<String>>) saveResult1).result();
        var category2 = ((Result.Success<CategoryModel, List<String>>) saveResult2).result();


        // Act
        var deleteResult1 = categoryFacade.delete(category1.id());
        var deleteResult2 = categoryFacade.delete(category2.id());

        // Assert
        assertInstanceOf(Result.Success.class, deleteResult1);
        assertInstanceOf(Result.Success.class, deleteResult2);

        assertInstanceOf(Result.Error.class, categoryFacade.get(category1.id()));
        assertInstanceOf(Result.Error.class, categoryFacade.get(category2.id()));
    }

    @Test
    public void testGetAllWhenEmpty() {
        // Act
        var allResult = categoryFacade.getAll();

        // Assert
        assertInstanceOf(Result.Success.class, allResult);
        var allCategories = ((Result.Success<List<CategoryModel>, String>) allResult).result();
        assertNotNull(allCategories);
        assertTrue(allCategories.isEmpty());
    }

    @Test
    public void testAddCategoryWithSpecialCharactersInName() {
        // Arrange
        var specialCategory = new CategoryModel("Special@#Category!", "#FFFFFF");

        // Act
        var savedResult = categoryFacade.save(specialCategory);

        // Assert
        assertInstanceOf(Result.Success.class, savedResult);
        var savedCategory = ((Result.Success<CategoryModel, List<String>>) savedResult).result();
        assertNotNull(savedCategory);
        assertEquals("Special@#Category!", savedCategory.name());
        assertEquals("#FFFFFF", savedCategory.color());
    }
}
