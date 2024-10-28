package gusto.BL.models;

import gusto.BL.models.interfaces.IModel;

public record IngredientModel(int id,
                              String name,
                              int kcal) implements IModel {
    public IngredientModel(String name, int kcal) {
        this(IModel.CREATIONAL_ID, name, kcal);
    }
}
