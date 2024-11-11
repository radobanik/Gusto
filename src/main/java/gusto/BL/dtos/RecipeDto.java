package gusto.BL.dtos;

import java.time.LocalDateTime;
import java.util.List;

public record RecipeDto(
        int id,
        String name,
        String description,
        List<RecipeIngredientDto> recipeIngredients,
        int categoryId,
        String instructions,
        int portions,
        int preparationTime
) { }