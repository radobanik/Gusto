package gusto.business.models;

import gusto.business.models.interfaces.IModel;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;
import java.util.List;

public record RecipeDetailModel(
        int id,

        @NotNull
        @NotBlank(message = "Name must not be blank")
        @Size(max = 100, message = "Name must not exceed 100 characters")
        String name,

        @NotNull
        @NotBlank(message = "Description must not be blank")
        @Size(max = 150, message = "Description must not exceed 100 characters")
        String description,
        List<RecipeIngredientModel> recipeIngredients,
        CategoryModel category,
        int categoryId,

        @NotNull
        @NotBlank(message = "Instructions must not be blank")
        @Size(max = 1000, message = "Instructions must not exceed 100 characters")
        String instructions,

        @Min(value = 1, message = "Portions must be greater than 0")
        int portions,

        @Min(value = 1, message = "Preparation time must be greater than 0")
        int preparationTime,

        LocalDateTime lastChange
) implements IModel {
    public RecipeDetailModel(String name, String description, List<RecipeIngredientModel> recipeIngredients, CategoryModel category, int categoryId, String instructions, int portions, int preparationTime, LocalDateTime lastChange) {
        this(IModel.CREATIONAL_ID, name, description, recipeIngredients, category, categoryId, instructions, portions, preparationTime, lastChange);
    }
}

