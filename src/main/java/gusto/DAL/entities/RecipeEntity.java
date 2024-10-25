package gusto.DAL.entities;

import gusto.DAL.entities.interfaces.IEntity;

import java.time.LocalDateTime;
import java.util.List;

public record RecipeEntity(
        int id,
        String name,
        String description,
        List<IngredientEntity> ingredients,
        CategoryEntity category,
        String instructions,
        int portions,
        int preparationTime,
        LocalDateTime lastChange) implements IEntity {

    public RecipeEntity(String name, String description, List<IngredientEntity> ingredients, CategoryEntity category, String instructions, int portions, int preparationTime, LocalDateTime lastChange) {
        this(IEntity.CREATIONAL_ID, name, description, ingredients, category, instructions, portions, preparationTime, lastChange);
    }
}
