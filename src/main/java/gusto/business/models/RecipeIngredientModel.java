package gusto.business.models;

import gusto.business.models.interfaces.IModel;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

public record RecipeIngredientModel(int id,
                                    IngredientModel ingredient,

                                    @NotNull
                                    int ingredientId,
                                    RecipeListModel recipe,

                                    @NotNull
                                    int recipeId,

                                    @NotNull
                                    @DecimalMin(value = "0.0", inclusive = false, message = "Quantity must be greater than 0")
                                    double quantity,

                                    UnitModel unit,

                                    @NotNull
                                    int unitId) implements IModel {
    public RecipeIngredientModel(IngredientModel ingredient, int ingredientId, RecipeListModel recipe, int recipeId, double quantity, UnitModel unit, int unitId) {
        this(IModel.CREATIONAL_ID, ingredient, ingredientId, recipe, recipeId, quantity, unit, unitId);
    }
}
