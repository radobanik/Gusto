package gusto.BL.models;

import java.util.List;

public record RecipeFilterModel(List<IngredientModel> recipe_ingredients,
                                CategoryModel recipe_category,
                                int portions,
                                int preparation_time) {
}
