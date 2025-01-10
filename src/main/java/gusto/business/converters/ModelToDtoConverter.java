package gusto.business.converters;

import gusto.business.dtos.*;
import gusto.business.models.*;
import gusto.business.utils.IdManager;

import java.util.List;
import java.util.stream.Collectors;

public class ModelToDtoConverter {
    private final IdManager unitIdMgr;
    private final IdManager categoryIdMgr;
    private final IdManager ingredientIdMgr;
    private final IdManager recipeIdMgr;
    private final IdManager recipeIngredientIdMgr;

    public ModelToDtoConverter() {
        unitIdMgr = new IdManager();
        categoryIdMgr = new IdManager();
        ingredientIdMgr = new IdManager();
        recipeIdMgr = new IdManager();
        recipeIngredientIdMgr = new IdManager();
    }

    public UnitDto convertUnit(UnitModel unitModel) {
        return new UnitDto(
                unitIdMgr.getOrCreateId(unitModel.id()),
                unitModel.name(),
                unitModel.baseUnit().getAbbreviation(),
                unitModel.quantityBaseUnit()
        );
    }

    public CategoryDto convertCategory(CategoryModel categoryModel) {
        return new CategoryDto(
                categoryIdMgr.getOrCreateId(categoryModel.id()),
                categoryModel.name(),
                categoryModel.color()
        );
    }

    public IngredientDto convertIngredient(IngredientModel ingredientModel) {
        return new IngredientDto(
                ingredientIdMgr.getOrCreateId(ingredientModel.id()),
                ingredientModel.name(),
                ingredientModel.kcal()
        );
    }

    public RecipeIngredientDto convertRecipeIngredient(RecipeIngredientModel recipeIngredientModel) {
        return new RecipeIngredientDto(
                recipeIngredientIdMgr.getOrCreateId(recipeIngredientModel.id()),
                convertIngredient(recipeIngredientModel.ingredient()).id(),
                recipeIngredientModel.quantity(),
                convertUnit(recipeIngredientModel.unit()).id()
        );
    }

    public RecipeDto convertRecipe(RecipeDetailModel recipeModel) {
        return new RecipeDto(
                recipeIdMgr.getOrCreateId(recipeModel.id()),
                recipeModel.name(),
                recipeModel.description(),
                getRecipeIngredientsByRecipe(recipeModel),
                convertCategory(recipeModel.category()).id(),
                recipeModel.instructions(),
                recipeModel.portions(),
                recipeModel.preparationTime()
        );
    }

    public RecipeDataDto convertRecipeData(RecipeDataModel recipeDataModel) {
        return new RecipeDataDto(
                recipeDataModel.units().stream()
                        .map(this::convertUnit)
                        .collect(Collectors.toList()),

                recipeDataModel.ingredients().stream()
                        .map(this::convertIngredient)
                        .collect(Collectors.toList()),

                recipeDataModel.categories().stream()
                        .map(this::convertCategory)
                        .collect(Collectors.toList()),

                recipeDataModel.recipes().stream()
                        .map(this::convertRecipe)
                        .collect(Collectors.toList())
        );
    }

    private List<RecipeIngredientDto> getRecipeIngredientsByRecipe(RecipeDetailModel recipeModel) {
        return recipeModel.recipeIngredients().stream()
                .map(this::convertRecipeIngredient)
                .collect(Collectors.toList());
    }

}
