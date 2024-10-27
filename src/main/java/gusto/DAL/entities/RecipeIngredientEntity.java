package gusto.DAL.entities;

import gusto.DAL.entities.interfaces.IEntity;

public record RecipeIngredientEntity(
        int id,
        IngredientEntity ingredient,
        int ingredientId,
        RecipeEntity recipe,
        int recipeId,
        double quantity,
        UnitEntity unit,
        int unitId) implements IEntity {

    public RecipeIngredientEntity(IngredientEntity ingredient, int ingredientId, RecipeEntity recipe, int recipeId, double quantity, UnitEntity unit, int unitId) {
        this(IEntity.CREATIONAL_ID, ingredient, ingredientId, recipe, recipeId, quantity, unit, unitId);
    }
}
