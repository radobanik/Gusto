package gusto.BL.models;

import gusto.BL.models.interfaces.IModel;

public record RecipeIngredientModel(int id,
                                    IngredientModel ingredient,
                                    int ingredientId,
                                    RecipeListModel recipe,
                                    int recipeId,
                                    double quantity,
                                    UnitModel unit,
                                    int unitId) implements IModel {
    public RecipeIngredientModel(IngredientModel ingredient, int ingredientId, RecipeListModel recipe, int recipeId, double quantity, UnitModel unit, int unitId) {
        this(IModel.CREATIONAL_ID, ingredient, ingredientId, recipe, recipeId, quantity, unit, unitId);
    }
}
