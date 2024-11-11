package gusto.BL.converters;

import com.fasterxml.jackson.annotation.JsonTypeInfo;
import gusto.BL.dtos.*;
import gusto.BL.models.*;
import gusto.BL.utils.IdManager;
import gusto.COMMON.utils.logger.interfaces.Logger;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

public class ModelToDtoConverter {
    private IdManager unitIdMgr;
    private IdManager categoryIdMgr;
    private IdManager ingredientIdMgr;
    private IdManager recipeIdMgr;
    private IdManager recipeIngredientIdMgr;

    public ModelToDtoConverter() {
        unitIdMgr = new IdManager();
        categoryIdMgr = new IdManager();
        ingredientIdMgr = new IdManager();
        recipeIdMgr = new IdManager();
        recipeIngredientIdMgr = new IdManager();
    }

    public UnitDto convertUnit(UnitModel unitModel) {
         return new UnitDto(
                unitIdMgr.getOrCreateId(unitModel),
                unitModel.name(),
                unitModel.baseUnit().getAbbreviation(),
                unitModel.quantityBaseUnit()
        );
    }

    public CategoryDto convertCategory(CategoryModel categoryModel) {
        return new CategoryDto(
                categoryIdMgr.getOrCreateId(categoryModel),
                categoryModel.name(),
                categoryModel.color()
        );
    }

    public IngredientDto convertIngredient(IngredientModel ingredientModel) {
        return new IngredientDto(
                ingredientIdMgr.getOrCreateId(ingredientModel),
                ingredientModel.name(),
                ingredientModel.kcal()
        );
    }

    public RecipeIngredientDto convertRecipeIngredient(RecipeIngredientModel recipeIngredientModel) {
        return new RecipeIngredientDto(
                recipeIngredientIdMgr.getOrCreateId(recipeIngredientModel),
                convertIngredient(recipeIngredientModel.ingredient()).id(),
                recipeIngredientModel.quantity(),
                convertUnit(recipeIngredientModel.unit()).id()
        );
    }

    public RecipeDto convertRecipe(RecipeDetailModel recipeModel) {
        return new RecipeDto(
                recipeIdMgr.getOrCreateId(recipeModel),
                recipeModel.name(),
                recipeModel.description(),
                getRecipeIngredientsByRecipe(recipeModel),
                recipeModel.categoryId(),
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
