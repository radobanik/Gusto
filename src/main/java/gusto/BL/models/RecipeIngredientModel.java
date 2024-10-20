package gusto.BL.models;

import gusto.BL.models.interfaces.IModel;
import gusto.DAL.entity.IngredientEntity;
import gusto.DAL.entity.RecipeEntity;
import gusto.DAL.entity.UnitEntity;

public record RecipeIngredientModel(int id,
                                    IngredientEntity ingredient,
                                    RecipeEntity recipe,
                                    double quantity,
                                    UnitEntity unit) implements IModel {
}
