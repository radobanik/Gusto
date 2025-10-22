package gusto.business.models;

import java.util.List;
import java.util.Optional;

public record RecipeFilterModel(List<IngredientModel> ingredients,
                                CategoryModel recipe_category,
                                Optional<Integer> portionsFrom,
                                Optional<Integer> portionsTo,
                                Optional<Integer> preparationTimeFrom,
                                Optional<Integer> preparationTimeTo) {
}
