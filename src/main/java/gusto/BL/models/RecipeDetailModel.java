package gusto.BL.models;

import gusto.BL.models.interfaces.IModel;

import java.time.LocalDateTime;
import java.util.List;

public record RecipeDetailModel(
        int id,
        String name,
        String description,
        List<RecipeIngredientModel> recipeIngredients,
        CategoryModel category,
        int categoryId,
        String instructions,
        int portions,
        int preparationTime,
        LocalDateTime lastChange
) implements IModel {
    public RecipeDetailModel(String name, String description, List<RecipeIngredientModel> recipeIngredients, CategoryModel category, int categoryId, String instructions, int portions, int preparationTime, LocalDateTime lastChange) {
        this(IModel.CREATIONAL_ID, name, description, recipeIngredients, category, categoryId, instructions, portions, preparationTime, lastChange);
    }
}

