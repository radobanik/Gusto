package gusto.APP.controller;

import gusto.BL.models.IngredientModel;
import gusto.BL.models.RecipeIngredientModel;
import gusto.BL.models.UnitModel;
import gusto.COMMON.enums.BaseUnit;
import gusto.APP.model.ComboBoxModelAdapter;

import gusto.APP.view.dialogs.RecipeIngredientDialog;

import javax.swing.*;
import java.awt.event.ActionEvent;

public class RecipeIngredientDialogController extends EntityDialogController<RecipeIngredientModel, RecipeIngredientDialog> {
    private final RecipeIngredientModel recipeIngredientModel;
    private final ComboBoxModel<IngredientModel> ingredientModel;
    private final ComboBoxModel<UnitModel> unitModel;

    public RecipeIngredientDialogController(RecipeIngredientModel ingredient,
                                            ListModel<IngredientModel> ingredientsListModel,
                                            ListModel<UnitModel> unitsListModel) {
        super(new RecipeIngredientDialog());
        this.recipeIngredientModel = ingredient;
        ingredientModel = new ComboBoxModelAdapter<>(ingredientsListModel);
        unitModel = new ComboBoxModelAdapter<>(unitsListModel);
        if (recipeIngredientModel != null) {
            setViewValues();
        }
        setModels();

        dialog.setAddAction(new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                addAction();
            }
        });
    }

    private void setViewValues() {
        dialog.setQuantity(recipeIngredientModel.quantity());
    }

    private void setModels() {
        dialog.setIngredientModel(ingredientModel);
        dialog.setUnitModel(unitModel);
        unitModel.setSelectedItem(new UnitModel(5, "S", BaseUnit.GRAM, 50)); // TODO: replace with recipeIngredientModel.unit()
    }

    @Override
    public RecipeIngredientModel getEntity() {
        return recipeIngredientModel;
    }

    @Override
    public boolean validate() {
        return true;
    }

    private void addAction() {
        IngredientDialogController idc = new IngredientDialogController(null);
        idc.showDialog(dialog.getMainPanel(), "New ingredient");
    }
}
