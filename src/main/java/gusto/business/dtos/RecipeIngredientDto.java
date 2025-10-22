package gusto.business.dtos;

public record RecipeIngredientDto(
        int id,
        int ingredientId,
        double quantity,
        int unitId
) {
}