package gusto.DAL.database.tests;

import gusto.DAL.entity.RecipeEntity;
import gusto.DAL.entity.IngredientEntity;
import gusto.DAL.entity.RecipeIngredientEntity;
import gusto.DAL.entity.UnitEntity;
import gusto.DAL.entity.CategoryEntity;
import gusto.DAL.database.H2DbContext;
import gusto.DAL.repository.*;
import gusto.COMMON.enums.BaseUnit;
import gusto.DAL.repository.interfaces.CategoryRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class RecipeIngredientRepositoryImplTest {

    private RecipeIngredientRepositoryImpl recipeIngredientRepository;
    private H2DbContext dbContext;
    private IngredientRepositoryImpl ingredientRepository;
    private RecipeRepositoryImpl recipeRepository;
    private UnitRepositoryImpl unitRepository;
    private CategoryRepositoryImpl categoryRepository;

    @BeforeEach
    public void setUp() {
        dbContext = new H2DbContext();
        recipeIngredientRepository = new RecipeIngredientRepositoryImpl(dbContext);
        ingredientRepository = new IngredientRepositoryImpl(dbContext);
        recipeRepository = new RecipeRepositoryImpl(dbContext);
        unitRepository = new UnitRepositoryImpl(dbContext);
        categoryRepository = new CategoryRepositoryImpl(dbContext);
        dbContext.cleanDatabase();
    }

    @AfterEach
    public void tearDown() {
        dbContext.dropAllTables();
    }

    @Test
    public void testAddAndGetById() {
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

        RecipeIngredientEntity retrieved = recipeIngredientRepository.getById(1);
        assertNotNull(retrieved);
        assertEquals(ingredient.getId(), retrieved.getIngredient().getId());
        assertEquals(recipe.getId(), retrieved.getRecipe().getId());
        assertEquals(200.0, retrieved.getQuantity());
        assertEquals(unit.getId(), retrieved.getUnit().getId());
    }

    @Test
    public void testUpdate() {
        UnitEntity unit = new UnitEntity("Liter", BaseUnit.MILLILITER, 1000.0);
        unitRepository.add(unit);
        unit = unitRepository.getById(1);

        IngredientEntity ingredient = new IngredientEntity("Sugar", 300);
        ingredientRepository.add(ingredient);
        ingredient = ingredientRepository.getById(1);

        CategoryEntity category = new CategoryEntity("Syrup", "WHITE");
        categoryRepository.add(category);
        category = categoryRepository.getById(1);

        List<IngredientEntity> ingredients = new ArrayList<>();
        ingredients.add(ingredient);

        RecipeEntity recipe = new RecipeEntity("Syrup", ingredients, category, "Dissolve sugar in water.", 4, 10);
        recipeRepository.add(recipe);
        recipe = recipeRepository.getById(1);

        RecipeIngredientEntity recipeIngredient = new RecipeIngredientEntity(0, ingredient, recipe, 100.0, unit);
        recipeIngredientRepository.add(recipeIngredient);
        recipeIngredient = recipeIngredientRepository.getById(1);

        recipeIngredient.setQuantity(150.0);
        recipeIngredientRepository.update(recipeIngredient);

        RecipeIngredientEntity retrieved = recipeIngredientRepository.getById(1);
        assertNotNull(retrieved);
        assertEquals(150.0, retrieved.getQuantity());
    }

    @Test
    public void testDelete() {
        UnitEntity unit = new UnitEntity("Teaspoon", BaseUnit.MILLILITER, 5.0);
        unitRepository.add(unit);
        unit = unitRepository.getById(1);

        IngredientEntity ingredient = new IngredientEntity("Salt", 90);
        ingredientRepository.add(ingredient);
        ingredient = ingredientRepository.getById(1);

        CategoryEntity category = new CategoryEntity("Soup", "BLUE");
        categoryRepository.add(category);
        category = categoryRepository.getById(1);

        List<IngredientEntity> ingredients = new ArrayList<>();
        ingredients.add(ingredient);

        RecipeEntity recipe = new RecipeEntity("Soup", ingredients, category, "Boil water and add salt.", 2, 5);
        recipeRepository.add(recipe);
        recipe = recipeRepository.getById(1);

        RecipeIngredientEntity recipeIngredient = new RecipeIngredientEntity(0, ingredient, recipe, 1.0, unit);
        recipeIngredientRepository.add(recipeIngredient);

        RecipeIngredientEntity retrieved = recipeIngredientRepository.getById(1);
        assertNotNull(retrieved);

        recipeIngredientRepository.delete(1);

        retrieved = recipeIngredientRepository.getById(1);
        assertNull(retrieved);
    }

    @Test
    public void testGetAll() {
        UnitEntity unit1 = new UnitEntity("Cup", BaseUnit.MILLILITER, 250.0);
        unitRepository.add(unit1);
        unit1 = unitRepository.getById(1);

        UnitEntity unit2 = new UnitEntity("Ounce", BaseUnit.MILLILITER, 29.5735);
        unitRepository.add(unit2);
        unit2 = unitRepository.getById(2);

        IngredientEntity ingredient1 = new IngredientEntity("Butter", 200);
        ingredientRepository.add(ingredient1);
        ingredient1 = ingredientRepository.getById(1);

        IngredientEntity ingredient2 = new IngredientEntity("Milk", 200);
        ingredientRepository.add(ingredient2);
        ingredient2 = ingredientRepository.getById(2);

        CategoryEntity category1 = new CategoryEntity("Dessert", "GREEN");
        categoryRepository.add(category1);
        category1 = categoryRepository.getById(1);

        CategoryEntity category2 = new CategoryEntity("Drink", "GREEN");
        categoryRepository.add(category2);
        category2 = categoryRepository.getById(2);

        List<IngredientEntity> ingredients1 = new ArrayList<>();
        ingredients1.add(ingredient1);

        List<IngredientEntity> ingredients2 = new ArrayList<>();
        ingredients2.add(ingredient2);

        RecipeEntity recipe1 = new RecipeEntity("Cookie", ingredients1, category1, "Mix and bake.", 6, 30);
        recipeRepository.add(recipe1);
        recipe1 = recipeRepository.getById(1);

        RecipeEntity recipe2 = new RecipeEntity("Milkshake", ingredients2, category2, "Blend and serve.", 2, 5);
        recipeRepository.add(recipe2);
        recipe2 = recipeRepository.getById(2);

        recipeIngredientRepository.add(new RecipeIngredientEntity(0, ingredient1, recipe1, 150.0, unit1));
        recipeIngredientRepository.add(new RecipeIngredientEntity(0, ingredient2, recipe2, 2.0, unit2));

        List<RecipeIngredientEntity> ingredients = recipeIngredientRepository.getAll();
        assertEquals(2, ingredients.size());
        assertTrue(ingredients.stream().anyMatch(ri -> "Butter".equals(ri.getIngredient().getName())));
        assertTrue(ingredients.stream().anyMatch(ri -> "Milk".equals(ri.getIngredient().getName())));
    }
}
