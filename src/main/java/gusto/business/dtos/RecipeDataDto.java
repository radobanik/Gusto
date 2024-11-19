package gusto.business.dtos;

import java.util.List;

public record RecipeDataDto(
        List<UnitDto> units,
        List<IngredientDto> ingredients,
        List<CategoryDto> categories,
        List<RecipeDto> recipes
) { }