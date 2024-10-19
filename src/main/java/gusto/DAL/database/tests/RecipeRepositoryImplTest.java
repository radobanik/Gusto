package gusto.DAL.database.tests;

import gusto.COMMON.enums.BaseUnit;
import gusto.DAL.entity.*;
import gusto.DAL.repository.*;
import gusto.DAL.database.H2DbContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class RecipeRepositoryImplTest {

    private RecipeRepositoryImpl recipeRepository;
    private IngredientRepositoryImpl ingredientRepository;
    private CategoryRepositoryImpl categoryRepository;
    private UnitRepositoryImpl unitRepository;
    private RecipeIngredientRepositoryImpl recipeIngredientRepository;
    private H2DbContext dbContext;
    private CategoryEntity testCategory;

    @BeforeEach
    public void setUp() {
        dbContext = new H2DbContext();
        recipeRepository = new RecipeRepositoryImpl(dbContext);
        ingredientRepository = new IngredientRepositoryImpl(dbContext);
        categoryRepository = new CategoryRepositoryImpl(dbContext);
        unitRepository = new UnitRepositoryImpl(dbContext);
        recipeIngredientRepository = new RecipeIngredientRepositoryImpl(dbContext);

        dbContext.cleanDatabase();

        testCategory = new CategoryEntity(1, "Desert", "Green");
        categoryRepository.add(testCategory);
    }

    @AfterEach
    public void tearDown() {
        dbContext.dropAllTables();
    }

    @Test
    public void testAddAndGetById() {
        RecipeEntity recipe = new RecipeEntity("Test Recipe", List.of(), testCategory, "Instructions", 4, 30);
        recipeRepository.add(recipe);

        RecipeEntity retrievedRecipe = recipeRepository.getById(1);
        assertNotNull(retrievedRecipe);
        assertEquals("Test Recipe", retrievedRecipe.getName());
        assertEquals("Instructions", retrievedRecipe.getInstructions());
        assertEquals(4, retrievedRecipe.getPortions());
        assertEquals(30, retrievedRecipe.getPreparationTime());
        assertEquals(testCategory.getId(), retrievedRecipe.getCategory().getId());
    }

    @Test
    public void testUpdate() {
        RecipeEntity recipe = new RecipeEntity(0, "Recipe A", List.of(), testCategory, "Instructions A", 2, 15);
        recipeRepository.add(recipe);

        recipe = recipeRepository.getById(1);
        RecipeEntity updatedRecipe = new RecipeEntity(recipe.getId(), "Recipe B", List.of(), testCategory, "Instructions B", 4, 20);
        recipeRepository.update(updatedRecipe);

        RecipeEntity retrievedRecipe = recipeRepository.getById(1);
        assertNotNull(retrievedRecipe);
        assertEquals("Recipe B", retrievedRecipe.getName());
        assertEquals("Instructions B", retrievedRecipe.getInstructions());
        assertEquals(4, retrievedRecipe.getPortions());
        assertEquals(20, retrievedRecipe.getPreparationTime());
    }

    @Test
    public void testDelete() {
        RecipeEntity recipe = new RecipeEntity(0, "Recipe C", List.of(), testCategory, "Instructions C", 3, 10);
        recipeRepository.add(recipe);

        RecipeEntity retrievedRecipe = recipeRepository.getById(1);
        assertNotNull(retrievedRecipe);

        recipeRepository.delete(1);

        retrievedRecipe = recipeRepository.getById(1);
        assertNull(retrievedRecipe);
    }

    @Test
    public void testGetAll() {
        recipeRepository.add(new RecipeEntity(0, "Recipe D", List.of(), testCategory, "Instructions D", 2, 25));
        recipeRepository.add(new RecipeEntity(0, "Recipe E", List.of(), testCategory, "Instructions E", 4, 40));

        List<RecipeEntity> recipes = recipeRepository.getAll();
        assertEquals(2, recipes.size());
        assertTrue(recipes.stream().anyMatch(r -> "Recipe D".equals(r.getName())));
        assertTrue(recipes.stream().anyMatch(r -> "Recipe E".equals(r.getName())));
    }

    @Test
    public void testGetByName() {
        recipeRepository.add(new RecipeEntity(0, "Chocolate Cake", List.of(), testCategory, "Bake at 350°F", 8, 45));
        recipeRepository.add(new RecipeEntity(0, "Vanilla Cake", List.of(), testCategory, "Bake at 350°F", 8, 45));

        List<RecipeEntity> recipes = recipeRepository.getByName("Cake");
        assertEquals(2, recipes.size());
        assertTrue(recipes.stream().anyMatch(r -> "Chocolate Cake".equals(r.getName())));
        assertTrue(recipes.stream().anyMatch(r -> "Vanilla Cake".equals(r.getName())));
    }

    @Test
    public void testGetByCategory() {
        recipeRepository.add(new RecipeEntity(0, "Category Recipe", List.of(), testCategory, "Instructions for Category", 2, 20));

        List<RecipeEntity> recipes = recipeRepository.getByCategory(testCategory);
        assertEquals(1, recipes.size());
        assertEquals("Category Recipe", recipes.get(0).getName());
    }

    // todo
    @Test
    public void testGetByIngredient() {
        UnitEntity unit = new UnitEntity("Gram", BaseUnit.GRAM, 1.0);
        unitRepository.add(unit);
        unit = unitRepository.getById(1);

        IngredientEntity ingredient = new IngredientEntity("Flour", 100);
        ingredientRepository.add(ingredient);
        ingredient = ingredientRepository.getById(1);

        CategoryEntity category = new CategoryEntity("Dessert", "PURPLE");
        categoryRepository.add(category);
        category = categoryRepository.getById(1);

        List<IngredientEntity> ingredients = new ArrayList<>();
        ingredients.add(ingredient);

        RecipeEntity recipe = new RecipeEntity("Pancake", ingredients, category, "Mix ingredients and cook.", 4, 15);
        recipeRepository.add(recipe);
        recipe = recipeRepository.getById(1);

        RecipeIngredientEntity recipeIngredient = new RecipeIngredientEntity(0, ingredient, recipe, 200.0, unit);
        recipeIngredientRepository.add(recipeIngredient);

        List<RecipeEntity> recipes = recipeRepository.getByIngredient(ingredient);
        assertEquals(1, recipes.size());
        assertEquals("Pancake", recipes.get(0).getName());
    }
}
