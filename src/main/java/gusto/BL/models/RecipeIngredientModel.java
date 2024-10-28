package gusto.BL.models;

import gusto.BL.models.interfaces.IModel;

public record RecipeIngredientModel(int id,
                                    IngredientModel ingredient,
                                    RecipeListModel recipe,
                                    double quantity,
                                    UnitModel unit) implements IModel {
}
