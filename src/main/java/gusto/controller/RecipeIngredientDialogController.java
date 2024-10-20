package gusto.controller;

import gusto.DAL.entity.Ingredient;
import gusto.DAL.entity.Unit;
import gusto.model.ComboBoxModelAdapter;

import gusto.view.dialogs.RecipeIngredientDialog;

import javax.swing.*;

public class RecipeIngredientDialogController extends EntityDialogController<Ingredient, RecipeIngredientDialog> {
    private final Ingredient ingredient;
    private final ComboBoxModel<Unit> unitModel;

    public RecipeIngredientDialogController(Ingredient ingredient, ListModel<Unit> unitModel) {
        super(new RecipeIngredientDialog());
        this.ingredient = ingredient;
        this.unitModel = new ComboBoxModelAdapter<>(unitModel);
        setViewValues();
    }

    private void setViewValues() {
        dialog.setName(ingredient.getName());
        dialog.setQuantity(ingredient.getQuantity());
        dialog.setComboBox(unitModel);
        unitModel.setSelectedItem(ingredient.getUnit());
    }

    @Override
    public Ingredient getEntity() {
        ingredient.setName(dialog.getName());
        ingredient.setQuantity(Double.parseDouble(dialog.getQuantity()));
        ingredient.setUnit((Unit) unitModel.getSelectedItem());
        return ingredient;
    }

    @Override
    public boolean validate() {
        try {
            Double.parseDouble(dialog.getQuantity());
            return !dialog.getName().isEmpty();
        }
        catch (NumberFormatException e) {
            return false;
        }
    }
}
