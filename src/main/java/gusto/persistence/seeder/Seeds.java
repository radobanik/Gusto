package gusto.persistence.seeder;

import gusto.common.enums.BaseUnit;
import gusto.persistence.entities.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Seeds {
    private final List<IngredientEntity> ingredients = List.of(
            new IngredientEntity(1, "Flour", 12),
            new IngredientEntity(2, "Milk", 30),
            new IngredientEntity(3, "Eggs", 120)
    );

    private final List<CategoryEntity> categories = List.of(
            new CategoryEntity(1, "Vegan", "#66cdaa"),
            new CategoryEntity(2, "Easy To Prepare", "#ff6347"),
            new CategoryEntity(3, "Gluten-free", "#4b0082")
    );

    private final List<UnitEntity> units = List.of(
            new UnitEntity(1, "Milliliter", BaseUnit.MILLILITER, 1, true),
            new UnitEntity(2, "Gram", BaseUnit.GRAM, 1, true),
            new UnitEntity(3, "Pieces", BaseUnit.PIECES, 1, true),
            new UnitEntity(4, "Litre", BaseUnit.MILLILITER, 1000, false),
            new UnitEntity(5, "Teaspoon", BaseUnit.GRAM, 5, false)
    );

    private final List<RecipeEntity> recipes = List.of(
            new RecipeEntity(1, "Salad Caesar", "Some description", new ArrayList<>(), categories.get(0), 1, "Instructions - unclear", 1, 1, LocalDateTime.now()),
            new RecipeEntity(2, "Bread with butter", "Long ",
                    new ArrayList<>(), categories.get(1), 2, "Instructions - do you need them?",
                    1, 1, LocalDateTime.now())
    );

    private final List<RecipeIngredientEntity> recipeIngredients = List.of(
            new RecipeIngredientEntity(1, ingredients.get(0), ingredients.get(0).id(), recipes.get(0), recipes.get(0).id(), 50, units.get(3), units.get(3).id()),
            new RecipeIngredientEntity(2, ingredients.get(1), ingredients.get(1).id(), recipes.get(0), recipes.get(0).id(), 10, units.get(0), units.get(0).id())
    );

    public List<IngredientEntity> getIngredients() {
        return ingredients;
    }

    public List<CategoryEntity> getCategories() {
        return categories;
    }

    public List<RecipeEntity> getRecipes() {
        return recipes;
    }

    public List<UnitEntity> getUnits() {
        return units;
    }

    public List<RecipeIngredientEntity> getRecipeIngredients() {
        return recipeIngredients;
    }
}
