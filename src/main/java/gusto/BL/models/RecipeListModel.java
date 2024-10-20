package gusto.BL.models;

import gusto.BL.models.interfaces.IModel;

public record RecipeListModel(
        int id,
        String name,
        CategoryModel category,
        String description,
        int portions,
        int preparationTime
) implements IModel {
}
