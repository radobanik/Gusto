package gusto.APP.utils;

import gusto.BL.models.*;
import gusto.COMMON.enums.BaseUnit;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ModelGenerator {
    private final List<IngredientModel> ingredients;
    private final List<CategoryModel> categories;
    private final List<RecipeDetailModel> recipes;
    private final List<UnitModel> units;


    public ModelGenerator() {
        this.ingredients = List.of(
                new IngredientModel(0, "Flour", 12),
                new IngredientModel(1, "Milk", 30),
                new IngredientModel(2, "Eggs", 120)
        );

        this.categories = List.of(
                new CategoryModel(0, "Vegan", "#66cdaa"),
                new CategoryModel(1, "Easy To Prepare", "#ff6347"),
                new CategoryModel(2, "Gluten-free", "#4b0082")
        );

        this.units = List.of(
                new UnitModel(0, "Litre", BaseUnit.MILLILITER, 1000, false),
                new UnitModel(1, "Teaspoon", BaseUnit.GRAM, 5, false)
        );

        this.recipes = List.of(
                new RecipeDetailModel(0, "Salad Caesar", "Some description", new ArrayList<RecipeIngredientModel>(), categories.get(0), 1, "Instructions - unclear", 1, 1, LocalDateTime.now()),
                new RecipeDetailModel(1, "Bread with butter", "Long long long long long long long long long long long long long long long long long long long long long long long long long long long long long long long long long long long long long long long long long long long long long long long long long long long long long long long long long long long long long long long long long long long long long long long long long long long long description",
                        new ArrayList<RecipeIngredientModel>(), categories.get(2), 1, "Instructions - do you need them? They are boring so much much much much much much much much much much much much much much much much much much much much much much much much much much much much much much much much much much much much much much much much much much much much much much much much much much much much much much much much much much much much much much much much much much much much much much much much much much much much much much much much much much much much much much much much much much much much much much much much much much much much much much much ",
                        1, 1, LocalDateTime.now())
        );

        RecipeDetailModel r = recipes.get(0);
        RecipeListModel recipe = new RecipeListModel(r.id(), r.name(), r.category(), r.description(), r.portions(), r.preparationTime());
        var ri1 = new RecipeIngredientModel(ingredients.get(0), ingredients.get(0).id(), recipe, recipe.id(), 50, units.get(0), units.get(0).id());
        var ri2 = new RecipeIngredientModel(ingredients.get(1), ingredients.get(1).id(), recipe, recipe.id(), 0.5, units.get(1), units.get(1).id());
        r.recipeIngredients().addAll(List.of(ri1, ri2));
    }

    public List<IngredientModel> getIngredients() {
        return ingredients;
    }

    public List<CategoryModel> getCategories() {
        return categories;
    }

    public List<RecipeDetailModel> getRecipes() {
        return recipes;
    }

    public List<UnitModel> getUnits() {
        return units;
    }

    public StatisticsDetailModel getStatistics() {
        var output = new StatisticsDetailModel(new ArrayList<>());

        var i = 0;
        for (var category : categories) {
            var count = this.recipes.stream().map(recipe -> recipe.category() == category).filter(val -> val).count();
            var percentage = ((float) count / (long) recipes.size()) * 100;
            output.categoryStats().add(new StatisticsListModel(category.name(), category.color(), (int) count, percentage));
        }
        return output;
    }


}
