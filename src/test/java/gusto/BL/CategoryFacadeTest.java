package gusto.BL;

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
            logger.logError(ErrorMessageFormatter.formatError("Error droppin database"));
        }
    }

    @Test
    public void testAddCategory() {
        // Arrange
        CategoryModel newCategory = new CategoryModel("Test Category", "#FFFFFF");

        // Act
        CategoryModel savedCategory = categoryFacade.save(newCategory);

        // Assert
        assertNotNull(savedCategory);
        assertEquals("Test Category", savedCategory.name());
        assertEquals("#FFFFFF", savedCategory.color());
        assertNotEquals(0, savedCategory.id());
    }

    @Test
    public void testGetCategory() {
        // Arrange
        CategoryModel newCategory = new CategoryModel("Another Category", "#FFFFFF");
        CategoryModel savedCategory = categoryFacade.save(newCategory);
        assertNotNull(savedCategory);

        // Act
        CategoryModel retrievedCategory = categoryFacade.get(savedCategory.id());

        // Assert
        assertNotNull(retrievedCategory);
        assertEquals(savedCategory.id(), retrievedCategory.id());
        assertEquals("Another Category", retrievedCategory.name());
        assertEquals("#FFFFFF", retrievedCategory.color());
    }

    @Test
    public void testGetNonExistentCategory() {
        // Act
        CategoryModel result = categoryFacade.get(999);

        // Assert
        assertNull(result);
    }

    @Test
    public void testGetAllCategories() {
        // Arrange
        CategoryModel category1 = new CategoryModel("Category One", "#FFFFFF");
        CategoryModel category2 = new CategoryModel("Category Two", "#FFFFFF");
        categoryFacade.save(category1);
        categoryFacade.save(category2);

        // Act
        var allCategories = categoryFacade.getAll();

        // Assert
        assertNotNull(allCategories);
        assertTrue(allCategories.size() >= 2);
    }

    @Test
    public void testDeleteCategory() {
        // Arrange
        CategoryModel newCategory = new CategoryModel("To Be Deleted", "#FFFFFF");
        CategoryModel savedCategory = categoryFacade.save(newCategory);
        assertNotNull(savedCategory);

        // Act
        categoryFacade.delete(savedCategory.id());

        // Assert
        assertNull(categoryFacade.get(savedCategory.id()));
    }

    @Test
    public void testDeleteNonExistentCategory() {
        // Act & Assert
        assertDoesNotThrow(() -> categoryFacade.delete(999));
    }

    @Test
    public void testAddCategoryWithEmptyName() {
        // Arrange
        CategoryModel newCategory = new CategoryModel("", "#FFFFFF");

        // Act
        CategoryModel savedCategory = categoryFacade.save(newCategory);

        // Assert
        assertNull(savedCategory);
    }

    @Test
    public void testAddCategoryWithNullName() {
        // Arrange
        CategoryModel newCategory = new CategoryModel(null, "#FFFFFF");

        // Act
        CategoryModel savedCategory = categoryFacade.save(newCategory);

        // Assert
        assertNull(savedCategory);
    }

    @Test
    public void testAddCategoryWithNullColor() {
        // Arrange
        CategoryModel newCategory = new CategoryModel("Test Category", null);

        // Act
        CategoryModel savedCategory = categoryFacade.save(newCategory);

        // Assert
        assertNull(savedCategory);
    }

    @Test
    public void testUpdateCategory() {
        // Arrange
        CategoryModel originalCategory = new CategoryModel("Original Category", "#FFFFFF");
        CategoryModel savedCategory = categoryFacade.save(originalCategory);
        assertNotNull(savedCategory);

        // Act
        CategoryModel updatedCategory = new CategoryModel(savedCategory.id(), "Updated Category", "#FFFFFA");
        CategoryModel result = categoryFacade.update(updatedCategory);

        // Assert
        assertNotNull(result);
        assertEquals("Updated Category", result.name());
        assertEquals("#FFFFFA", result.color());
    }

    @Test
    public void testDeleteMultipleCategories() {
        // Arrange
        CategoryModel category1 = new CategoryModel("Category 1", "#FFFFFF");
        CategoryModel category2 = new CategoryModel("Category 2", "#FFFFFF");
        CategoryModel savedCategory1 = categoryFacade.save(category1);
        CategoryModel savedCategory2 = categoryFacade.save(category2);

        // Act
        categoryFacade.delete(savedCategory1.id());
        categoryFacade.delete(savedCategory2.id());

        // Assert
        assertNull(categoryFacade.get(savedCategory1.id()));
        assertNull(categoryFacade.get(savedCategory2.id()));
    }

    @Test
    public void testGetAllWhenEmpty() {
        // Act
        var allCategories = categoryFacade.getAll();

        // Assert
        assertNotNull(allCategories);
        assertTrue(allCategories.isEmpty());
    }

    @Test
    public void testAddCategoryWithSpecialCharactersInName() {
        // Arrange
        CategoryModel specialCategory = new CategoryModel("Special@#Category!", "#FFFFFF");

        // Act
        CategoryModel savedCategory = categoryFacade.save(specialCategory);

        // Assert
        assertNotNull(savedCategory);
        assertEquals("Special@#Category!", savedCategory.name());
        assertEquals("#FFFFFF", savedCategory.color());
    }
}
