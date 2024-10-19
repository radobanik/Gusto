package gusto.BL.models;

import gusto.BL.models.interfaces.IModel;

public record IngredientModel(int id,
                              String name,
                              double quantity,
                              UnitModel unit) implements IModel {
}
