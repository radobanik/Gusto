package gusto.APP.controller;

import gusto.APP.model.ComboBoxModelAdapter;
import gusto.APP.model.RecipeIngredientsTableModel;
import gusto.APP.utils.utils;
import gusto.APP.view.dialogs.RecipeDetailDialog;
import gusto.APP.view.dialogs.RecipeDialog;
import gusto.BL.models.CategoryModel;
import gusto.BL.models.IngredientModel;
import gusto.BL.models.RecipeDetailModel;
import gusto.BL.models.UnitModel;

import javax.swing.*;
import java.awt.event.ActionEvent;

public class RecipeDetailDialogController extends EntityDialogController<RecipeDetailModel, RecipeDetailDialog> {
    private final RecipeDetailModel recipe;
    private final RecipeIngredientsTableModel ingredientsTableModel;

    public RecipeDetailDialogController(RecipeDetailModel recipe) {
        super(new RecipeDetailDialog());
        this.recipe = recipe;

        this.ingredientsTableModel = new RecipeIngredientsTableModel(recipe.recipeIngredients(), false);
        setValues();
    }

    private void setValues() {
        dialog.setName(recipe.name());
        dialog.setDescription(recipe.description());

        dialog.setCategory(recipe.category());

        dialog.setPortions(recipe.portions());
        dialog.setTimeToPrepare(recipe.preparationTime());

        dialog.setIngredientsTableModel(ingredientsTableModel);

        dialog.setInstructions(recipe.instructions());
    }

    @Override
    public RecipeDetailModel getEntity() {
        return recipe;
    }

    @Override
    public boolean validate() {
        return true;
    }
}
