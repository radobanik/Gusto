package gusto.business;

import gusto.AppContext;
import gusto.business.facades.StatisticsFacadeImpl;
import gusto.business.models.StatisticsDetailModel;
import gusto.persistence.entities.CategoryEntity;
import gusto.persistence.entities.RecipeEntity;
import gusto.persistence.repository.interfaces.CategoryRepository;
import gusto.persistence.repository.interfaces.RecipeRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

public class StatisticsFacadeTest extends BLTestsBase {

    private final StatisticsFacadeImpl statisticsFacadeImpl;

    StatisticsFacadeTest() {
        statisticsFacadeImpl = AppContext.getContext().getBean(StatisticsFacadeImpl.class);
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
    public void testGetRecipeCountByCategory_NoRecipes() {
        // Act
        var result = statisticsFacadeImpl.getRecipeCountByCategory();

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    public void testGetRecipeCountByCategory_WithRecipesInMultipleCategories() {
        // Arrange
        var category1 = new CategoryEntity(1, "Dessert", "#FFDDC1");
        var category2 = new CategoryEntity(2, "Main Course", "#C1FFD7");
        AppContext.getContext().getBean(CategoryRepository.class).add(category1);
        AppContext.getContext().getBean(CategoryRepository.class).add(category2);

        var recipe1 = new RecipeEntity("Chocolate Cake", "", new ArrayList<>(), category1, 1, "", 4, 5, LocalDateTime.now());
        var recipe2 = new RecipeEntity("Steak", "", new ArrayList<>(), category2, 2, "", 4, 5, LocalDateTime.now());
        var recipe3 = new RecipeEntity("Fruit Tart", "", new ArrayList<>(), category1, 1, "", 4, 5, LocalDateTime.now());
        AppContext.getContext().getBean(RecipeRepository.class).add(recipe1);
        AppContext.getContext().getBean(RecipeRepository.class).add(recipe2);
        AppContext.getContext().getBean(RecipeRepository.class).add(recipe3);

        // Act
        var result = statisticsFacadeImpl.getRecipeCountByCategory();

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());

        var dessertStats = result.stream()
                .filter(stat -> "Dessert".equals(stat.categoryName()))
                .findFirst()
                .orElse(null);
        assertNotNull(dessertStats);
        assertEquals(2, dessertStats.recipeCount());

        var mainCourseStats = result.stream()
                .filter(stat -> "Main Course".equals(stat.categoryName()))
                .findFirst()
                .orElse(null);
        assertNotNull(mainCourseStats);
        assertEquals(1, mainCourseStats.recipeCount());
    }

    @Test
    public void testGetStatisticsDetail() {
        // Arrange
        var category = new CategoryEntity(1, "Appetizer", "#A1B2C3");
        AppContext.getContext().getBean(CategoryRepository.class).add(category);

        var recipe = new RecipeEntity("Bruschetta", "", new ArrayList<>(), category, 1, "", 4, 5, LocalDateTime.now());
        AppContext.getContext().getBean(RecipeRepository.class).add(recipe);

        // Act
        StatisticsDetailModel detail = statisticsFacadeImpl.getStatisticsDetail();

        // Assert
        assertNotNull(detail);
        assertNotNull(detail.categoryStats());
        assertEquals(1, detail.categoryStats().size());

        var appetizerStats = detail.categoryStats().get(0);
        assertEquals("Appetizer", appetizerStats.categoryName());
        assertEquals(1, appetizerStats.recipeCount());
    }

    @Test
    public void testGetRecipeCountByCategory_CategoryWithoutRecipes() {
        // Arrange
        var category = new CategoryEntity(3, "Snack", "#CCCCFF");
        AppContext.getContext().getBean(CategoryRepository.class).add(category);

        // Act
        var result = statisticsFacadeImpl.getRecipeCountByCategory();

        // Assert
        assertNotNull(result);
        assertTrue(result.stream().noneMatch(stat -> "Snack".equals(stat.categoryName())));
    }

    @Test
    public void testGetRecipeCountByCategory_MultipleCategoriesSameColor() {
        // Arrange
        var category1 = new CategoryEntity(4, "Beverages", "#FFD700");
        var category2 = new CategoryEntity(5, "Soups", "#FFD700");
        AppContext.getContext().getBean(CategoryRepository.class).add(category1);
        AppContext.getContext().getBean(CategoryRepository.class).add(category2);

        var recipe1 = new RecipeEntity("Orange Juice", "", new ArrayList<>(), category1, 1, "", 4, 5, LocalDateTime.now());
        var recipe2 = new RecipeEntity("Tomato Soup", "", new ArrayList<>(), category2, 2, "", 4, 5, LocalDateTime.now());
        AppContext.getContext().getBean(RecipeRepository.class).add(recipe1);
        AppContext.getContext().getBean(RecipeRepository.class).add(recipe2);

        // Act
        var result = statisticsFacadeImpl.getRecipeCountByCategory();

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
    }

    @Test
    public void testGetRecipeCountByCategory_NoCategories() {
        // Act
        var result = statisticsFacadeImpl.getRecipeCountByCategory();

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }
}
