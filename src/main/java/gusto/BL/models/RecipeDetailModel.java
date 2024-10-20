package gusto.BL.models;

import gusto.BL.models.interfaces.IModel;

import java.util.List;

public record RecipeDetailModel(
        int id,
        String name,
        List<IngredientModel> ingredients,
        CategoryModel category,
        String instructions,
        String description,
        int portions,
        int preparationTime
) implements IModel {

}

