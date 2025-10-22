package gusto.business.models;

import gusto.business.models.interfaces.IModel;
import gusto.business.validation.base.NameValidation;
import gusto.business.validation.recipe.*;
import jakarta.validation.GroupSequence;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;
import java.util.List;

@GroupSequence({RecipeDetailModel.class, NameValidation.class, DescriptionValidation.class, InstructionsValidation.class, CategoryValidation.class, PortionValidation.class, PreparationTimeValidation.class})
public record RecipeDetailModel(
        int id,

        @NotNull(groups = NameValidation.class)
        @NotBlank(groups = NameValidation.class, message = "Name must not be blank")
        @Size(groups = NameValidation.class, max = 100, message = "Name must not exceed 100 characters")
        String name,

        @NotNull(groups = DescriptionValidation.class)
        @Size(groups = DescriptionValidation.class, max = 150, message = "Description must not exceed 100 characters")
        String description,

        List<RecipeIngredientModel> recipeIngredients,
        CategoryModel category,

        @Min(groups = CategoryValidation.class, value = 1, message = "Recipe should have category assigned")
        int categoryId,

        @NotNull(groups = InstructionsValidation.class)
        @Size(groups = InstructionsValidation.class, max = 1000, message = "Instructions must not exceed 100 characters")
        String instructions,

        @Min(groups = PortionValidation.class, value = 1, message = "Portions must be greater than 0")
        int portions,

        @Min(groups = PreparationTimeValidation.class, value = 1, message = "Preparation time must be greater than 0")
        int preparationTime,

        LocalDateTime lastChange
) implements IModel {
    public RecipeDetailModel(String name, String description, List<RecipeIngredientModel> recipeIngredients, CategoryModel category, int categoryId, String instructions, int portions, int preparationTime, LocalDateTime lastChange) {
        this(IModel.CREATIONAL_ID, name, description, recipeIngredients, category, categoryId, instructions, portions, preparationTime, lastChange);
    }
}

