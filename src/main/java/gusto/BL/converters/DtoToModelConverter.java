package gusto.BL.converters;

import gusto.BL.dtos.*;
import gusto.BL.models.*;
import gusto.BL.models.interfaces.IModel;
import gusto.COMMON.enums.BaseUnit;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

public class DtoToModelConverter {

    private final List<UnitDto> unitDtos;
    private final List<CategoryDto> categoryDtos;
    private final List<IngredientDto> ingredientDtos;

    public DtoToModelConverter(List<UnitDto> unitDtos, List<CategoryDto> categoryDtos, List<IngredientDto> ingredientDtos) {
        this.unitDtos = unitDtos;
        this.categoryDtos = categoryDtos;
        this.ingredientDtos = ingredientDtos;
    }

    public UnitModel convertUnit(UnitDto unitDto) {
        return new UnitModel(
                unitDto.name(),
                BaseUnit.fromAbbreviation(unitDto.baseUnit()),
                unitDto.quantityBaseUnit(),
                unitDto.isBase()
        );
    }

    public IngredientModel convertIngredient(IngredientDto ingredientDto) {
        return new IngredientModel(
                ingredientDto.name(),
                ingredientDto.kcal()
        );
    }

    public CategoryModel convertCategory(CategoryDto categoryDto) {
        return new CategoryModel(
                categoryDto.name(),
                categoryDto.color()
        );
    }

    public RecipeDetailModel convertRecipe(RecipeDto recipeDto) {
        return new RecipeDetailModel(
                recipeDto.name(),
                recipeDto.description(),
                convertRecipeIngredients(recipeDto),
                convertCategory(getCategoryDtoRecipe(recipeDto)),
                recipeDto.categoryId(),
                recipeDto.instructions(),
                recipeDto.portions(),
                recipeDto.preparationTime(),
                LocalDateTime.now()
        );
    }

    public List<RecipeIngredientModel> convertRecipeIngredients(RecipeDto recipeDto) {
        return recipeDto.recipeIngredients().stream()
                .map(recipeIngredientDto -> new RecipeIngredientModel(
                        convertIngredient(getIngredientDtoByRecipeIngredient(recipeIngredientDto)),
                        getIngredientDtoByRecipeIngredient(recipeIngredientDto).id(),
                        getRecipeListModelByRecipe(recipeDto),
                        IModel.CREATIONAL_ID,
                        recipeIngredientDto.quantity(),
                        convertUnit(getUnitDtoByRecipeIngredient(unitDtos, recipeIngredientDto)),
                        getUnitDtoByRecipeIngredient(unitDtos, recipeIngredientDto).id()
                ))
                .collect(Collectors.toList());
    }

    private CategoryDto getCategoryDtoRecipe(RecipeDto recipeDto) {
        return categoryDtos.stream()
                .filter(categoryDto -> categoryDto.id() == recipeDto.categoryId())
                .findFirst()
                .orElse(null);
    }

    private IngredientDto getIngredientDtoByRecipeIngredient(RecipeIngredientDto recipeIngredientDto) {
        return ingredientDtos.stream()
                .filter(ingredientDto -> ingredientDto.id() == recipeIngredientDto.ingredientId())
                .findFirst()
                .orElse(null);
    }

    private RecipeListModel getRecipeListModelByRecipe(RecipeDto recipeDto) {
        return new RecipeListModel(
                recipeDto.name(),
                convertCategory(getCategoryDtoRecipe(recipeDto)),
                recipeDto.description(),
                recipeDto.portions(),
                recipeDto.preparationTime()
        );
    }

    private UnitDto getUnitDtoByRecipeIngredient(List<UnitDto> unitDtos, RecipeIngredientDto recipeIngredientDto) {
        return unitDtos.stream()
                .filter(unitDto -> unitDto.id() == recipeIngredientDto.unitId())
                .findFirst()
                .orElse(null);
    }
}