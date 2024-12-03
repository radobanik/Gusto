package gusto.app.controller;

import gusto.app.model.RecipeIngredientsTableModel;
import gusto.app.view.dialogs.RecipeDetailDialog;
import gusto.business.facades.RecipeFacadeImpl;
import gusto.business.models.RecipeDetailModel;

public class RecipeDetailDialogController extends ModelDialogController<RecipeDetailModel, RecipeDetailDialog> {
    private final RecipeDetailModel recipe;
    private final RecipeIngredientsTableModel ingredientsTableModel;

    public RecipeDetailDialogController(RecipeDetailModel recipe) {
        super(new RecipeDetailDialog());
        this.recipe = recipe;

        this.ingredientsTableModel = new RecipeIngredientsTableModel(recipe.recipeIngredients(), false, false);
        setValues();
    }

    private void setValues() {
        dialog.setName(recipe.name());
        dialog.setDescription(recipe.description());

        dialog.setCategory(recipe.category());

        dialog.setPortions(recipe.portions());
        dialog.setTimeToPrepare(recipe.preparationTime());
        dialog.setTotalNutritionValue(RecipeFacadeImpl.getOverallNutritionValue(recipe.recipeIngredients()));

        dialog.setIngredientsTableModel(ingredientsTableModel);

        dialog.setInstructions(recipe.instructions());
    }

    @Override
    public RecipeDetailModel getEntity() {
        return recipe;
    }

    @Override
    public boolean validateAndSave() {
        return false;
    }
}
