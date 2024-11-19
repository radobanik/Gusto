package gusto.business.converters;

import gusto.business.dtos.*;
import gusto.business.models.*;
import gusto.business.models.interfaces.IModel;
import gusto.common.enums.BaseUnit;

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
                unitDto.id(),
                unitDto.name(),
                BaseUnit.fromAbbreviation(unitDto.baseUnit()),
                unitDto.quantityBaseUnit(),
                false
        );
    }

    public IngredientModel convertIngredient(IngredientDto ingredientDto) {
        return new IngredientModel(
                ingredientDto.id(),
                ingredientDto.name(),
                ingredientDto.kcal()
        );
    }

    public CategoryModel convertCategory(CategoryDto categoryDto) {
        return new CategoryModel(
                categoryDto.id(),
                categoryDto.name(),
                categoryDto.color()
        );
    }

    public RecipeDetailModel convertRecipe(RecipeDto recipeDto) {
        return new RecipeDetailModel(
                recipeDto.id(),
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
                        recipeIngredientDto.id(),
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

    public RecipeDataModel convertRecipeData(RecipeDataDto recipeDataDto) {
        return new RecipeDataModel(
                recipeDataDto.units().stream()
                        .map(this::convertUnit)
                        .collect(Collectors.toList()),

                recipeDataDto.ingredients().stream()
                        .map(this::convertIngredient)
                        .collect(Collectors.toList()),

                recipeDataDto.categories().stream()
                        .map(this::convertCategory)
                        .collect(Collectors.toList()),

                recipeDataDto.recipes().stream()
                        .map(this::convertRecipe)
                        .collect(Collectors.toList())
        );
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