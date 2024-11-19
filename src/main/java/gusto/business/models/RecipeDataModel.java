package gusto.business.models;

import java.util.List;

public record RecipeDataModel(
        List<UnitModel> units,
        List<IngredientModel> ingredients,
        List<CategoryModel> categories,
        List<RecipeDetailModel> recipes
) { }
