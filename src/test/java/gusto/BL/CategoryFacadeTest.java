package gusto.BL;

import com.github.sviperll.result4j.Result;
import gusto.APP.config.ConfigLoader;
import gusto.BL.facades.CategoryFacade;
import gusto.BL.models.CategoryModel;
import gusto.COMMON.utils.error_message_formatter.ErrorMessageFormatter;
import gusto.COMMON.utils.logger.FileLogger;
import gusto.COMMON.utils.logger.interfaces.Logger;
import gusto.DAL.database.factories.DbContextFactoryImpl;
import gusto.DAL.database.factories.interfaces.DbContextFactory;
import gusto.DAL.database.interfaces.DbContext;
import gusto.DAL.unit_of_work.factories.UnitOfWorkFactoryImpl;
import gusto.DAL.unit_of_work.factories.interfaces.UnitOfWorkFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class CategoryFacadeTest {

    private CategoryFacade categoryFacade;
    private Logger logger;

    @BeforeEach
    public void setUp() {
        DbContextFactory<DbContext> dbContextFactory = new DbContextFactoryImpl(ConfigLoader.getDatabaseConfig());
        UnitOfWorkFactory unitOfWorkFactory = new UnitOfWorkFactoryImpl(dbContextFactory);
        logger = new FileLogger("TEST");
        categoryFacade = new CategoryFacade(unitOfWorkFactory, logger);
    }

    @AfterEach
    public void tearDown() {
        dropDatabase();
    }

    private void dropDatabase() {
        try {
            DbContext dbContext = new DbContextFactoryImpl(ConfigLoader.getDatabaseConfig()).CreateDbContext();
            dbContext.dropAllTables();
        } catch (Exception e) {
            logger.logError(ErrorMessageFormatter.formatError("Error dropping database"));
        }
    }

    @Test
    public void testAddCategory() {
        // Arrange
        CategoryModel newCategory = new CategoryModel("Test Category", "#FFFFFF");

        // Act
        var savedResult = categoryFacade.save(newCategory);

        // Assert
        assertInstanceOf(Result.Success<CategoryModel, List<String>>.class, savedResult);
        CategoryModel savedCategory = ((Result.Success<CategoryModel, List<String>>) savedResult).result();
        assertNotNull(savedCategory);
        assertEquals("Test Category", savedCategory.name());
        assertEquals("#FFFFFF", savedCategory.color());
        assertNotEquals(0, savedCategory.id());
    }

    @Test
    public void testGetCategory() {
        // Arrange
        CategoryModel newCategory = new CategoryModel("Another Category", "#FFFFFF");
        var savedResult = categoryFacade.save(newCategory);
        assertInstanceOf(Result.Success<CategoryModel, List<String>>.class, savedResult);
        CategoryModel savedCategory = ((Result.Success<CategoryModel, List<String>>) savedResult).result();

        // Act
        var retrievedResult = categoryFacade.get(savedCategory.id());

        // Assert
        assertInstanceOf(Result.Success<CategoryModel, String>.class, retrievedResult);
        CategoryModel retrievedCategory = ((Result.Success<CategoryModel, String>) retrievedResult).result();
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
        assertInstanceOf(Result.Error<CategoryModel, String>.class, result);
    }

    @Test
    public void testGetAllCategories() {
        // Arrange
        CategoryModel category1 = new CategoryModel("Category One", "#FFFFFF");
        CategoryModel category2 = new CategoryModel("Category Two", "#FFFFFF");
        categoryFacade.save(category1);
        categoryFacade.save(category2);

        // Act
        var allResult = categoryFacade.getAll();

        // Assert
        assertInstanceOf(Result.Success<List<CategoryModel>, String>.class, allResult);
        var allCategories = ((Result.Success<List<CategoryModel>, String>) allResult).result();
        assertNotNull(allCategories);
        assertTrue(allCategories.size() >= 2);
    }

    @Test
    public void testDeleteCategory() {
        // Arrange
        CategoryModel newCategory = new CategoryModel("To Be Deleted", "#FFFFFF");
        var savedResult = categoryFacade.save(newCategory);
        assertInstanceOf(Result.Success<CategoryModel, List<String>>.class, savedResult);
        CategoryModel savedCategory = ((Result.Success<CategoryModel, List<String>>) savedResult).result();

        // Act
        var deleteResult = categoryFacade.delete(savedCategory.id());

        // Assert
        assertInstanceOf(Result.Success<Void, String>.class, deleteResult);
        assertNull(((Result.Success<Void, String>) deleteResult).result());

        var retrievedResult = categoryFacade.get(savedCategory.id());
        assertInstanceOf(Result.Error<CategoryModel, String>.class, retrievedResult);
    }

    @Test
    public void testDeleteNonExistentCategory() {
        // Act & Assert
        assertDoesNotThrow(() -> {
            var result = categoryFacade.delete(999);
            assertInstanceOf(Result.Success<Void, String>.class, result);
        });
    }

    @Test
    public void testAddCategoryWithEmptyName() {
        // Arrange
        CategoryModel newCategory = new CategoryModel("", "#FFFFFF");

        // Act
        var savedResult = categoryFacade.save(newCategory);

        // Assert
        assertInstanceOf(Result.Error<CategoryModel, List<String>>.class, savedResult);
        assertFalse(((Result.Error<CategoryModel, List<String>>) savedResult).error().isEmpty());
    }

    @Test
    public void testAddCategoryWithNullName() {
        // Arrange
        CategoryModel newCategory = new CategoryModel(null, "#FFFFFF");

        // Act
        var savedResult = categoryFacade.save(newCategory);

        // Assert
        assertInstanceOf(Result.Error<CategoryModel, List<String>>.class, savedResult);
        assertFalse(((Result.Error<CategoryModel, List<String>>) savedResult).error().isEmpty());
    }

    @Test
    public void testAddCategoryWithNullColor() {
        // Arrange
        CategoryModel newCategory = new CategoryModel("Test Category", null);

        // Act
        var savedResult = categoryFacade.save(newCategory);

        // Assert
        assertInstanceOf(Result.Error<CategoryModel, List<String>>.class, savedResult);
        assertFalse(((Result.Error<CategoryModel, List<String>>) savedResult).error().isEmpty());
    }

    @Test
    public void testUpdateCategory() {
        // Arrange
        CategoryModel originalCategory = new CategoryModel("Original Category", "#FFFFFF");
        var savedResult = categoryFacade.save(originalCategory);
        assertInstanceOf(Result.Success<CategoryModel, List<String>>.class, savedResult);
        CategoryModel savedCategory = ((Result.Success<CategoryModel, List<String>>) savedResult).result();

        // Act
        CategoryModel updatedCategory = new CategoryModel(savedCategory.id(), "Updated Category", "#FFFFFA");
        var updateResult = categoryFacade.update(updatedCategory);

        // Assert
        assertInstanceOf(Result.Success<CategoryModel, List<String>>.class, updateResult);
        CategoryModel result = ((Result.Success<CategoryModel, List<String>>) updateResult).result();
        assertNotNull(result);
        assertEquals("Updated Category", result.name());
        assertEquals("#FFFFFA", result.color());
    }

    @Test
    public void testDeleteMultipleCategories() {
        // Arrange
        CategoryModel category1 = new CategoryModel("Category 1", "#FFFFFF");
        CategoryModel category2 = new CategoryModel("Category 2", "#FFFFFF");
        categoryFacade.save(category1);
        categoryFacade.save(category2);

        // Act
        var deleteResult1 = categoryFacade.delete(category1.id());
        var deleteResult2 = categoryFacade.delete(category2.id());

        // Assert
        assertInstanceOf(Result.Success<Void, String>.class, deleteResult1);
        assertInstanceOf(Result.Success<Void, String>.class, deleteResult2);

        assertInstanceOf(Result.Error<CategoryModel, String>.class, categoryFacade.get(category1.id()));
        assertInstanceOf(Result.Error<CategoryModel, String>.class, categoryFacade.get(category2.id()));
    }

    @Test
    public void testGetAllWhenEmpty() {
        // Act
        var allResult = categoryFacade.getAll();

        // Assert
        assertInstanceOf(Result.Success<List<CategoryModel>, String>.class, allResult);
        var allCategories = ((Result.Success<List<CategoryModel>, String>) allResult).result();
        assertNotNull(allCategories);
        assertTrue(allCategories.isEmpty());
    }

    @Test
    public void testAddCategoryWithSpecialCharactersInName() {
        // Arrange
        CategoryModel specialCategory = new CategoryModel("Special@#Category!", "#FFFFFF");

        // Act
        var savedResult = categoryFacade.save(specialCategory);

        // Assert
        assertInstanceOf(Result.Success<CategoryModel, List<String>>.class, savedResult);
        CategoryModel savedCategory = ((Result.Success<CategoryModel, List<String>>) savedResult).result();
        assertNotNull(savedCategory);
        assertEquals("Special@#Category!", savedCategory.name());
        assertEquals("#FFFFFF", savedCategory.color());
    }
}
