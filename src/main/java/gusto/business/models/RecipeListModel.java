package gusto.business.models;

import gusto.business.models.interfaces.IModel;

public record RecipeListModel(
        int id,
        String name,
        CategoryModel category,
        String description,
        int portions,
        int preparationTime
) implements IModel {
    public RecipeListModel(String name, CategoryModel category, String description, int portions, int preparationTime) {
        this(IModel.CREATIONAL_ID, name, category, description, portions, preparationTime);
    }
}
