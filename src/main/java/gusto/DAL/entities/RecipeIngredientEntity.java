package gusto.DAL.entities;

import gusto.DAL.entities.interfaces.IEntity;

public record RecipeIngredientEntity(
        int id,
        IngredientEntity ingredient,
        RecipeEntity recipe,
        double quantity,
        UnitEntity unit) implements IEntity {

    public RecipeIngredientEntity(IngredientEntity ingredient, RecipeEntity recipe, double quantity, UnitEntity unit) {
        this(IEntity.CREATIONAL_ID, ingredient, recipe, quantity, unit);
    }
}
