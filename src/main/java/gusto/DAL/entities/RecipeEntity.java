package gusto.DAL.entities;

import gusto.DAL.entities.interfaces.IEntity;

import java.time.LocalDateTime;
import java.util.List;

public record RecipeEntity(
        int id,
        String name,
        String description,
        List<RecipeIngredientEntity> recipeIngredients,
        CategoryEntity category,
        int categoryId,
        String instructions,
        int portions,
        int preparationTime,
        LocalDateTime lastChange) implements IEntity {

    public RecipeEntity(String name, String description, List<RecipeIngredientEntity> recipeIngredients, CategoryEntity category, int categoryId, String instructions, int portions, int preparationTime, LocalDateTime lastChange) {
        this(IEntity.CREATIONAL_ID, name, description, recipeIngredients, category, categoryId, instructions, portions, preparationTime, lastChange);
    }
}
