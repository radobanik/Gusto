package gusto.APP.controller;

import gusto.APP.model.ComboBoxModelAdapter;
import gusto.APP.view.dialogs.RecipeIngredientDialog;
import gusto.BL.models.IngredientModel;
import gusto.BL.models.RecipeIngredientModel;
import gusto.BL.models.UnitModel;
import gusto.COMMON.enums.BaseUnit;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.util.Objects;

public class RecipeIngredientDialogController extends EntityDialogController<RecipeIngredientModel, RecipeIngredientDialog> {
    private final RecipeIngredientModel recipeIngredientModel;
    private final ComboBoxModel<IngredientModel> ingredientListModel;
    private final ComboBoxModel<UnitModel> unitListModel;

    public RecipeIngredientDialogController(RecipeIngredientModel ingredient,
                                            ListModel<IngredientModel> ingredientsListModel,
                                            ListModel<UnitModel> unitsListModel) {
        super(new RecipeIngredientDialog());
        this.recipeIngredientModel = ingredient;
        ingredientListModel = new ComboBoxModelAdapter<>(ingredientsListModel);
        unitListModel = new ComboBoxModelAdapter<>(unitsListModel);
        if (!Objects.isNull(this.recipeIngredientModel)) {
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
        dialog.setIngredientModel(ingredientListModel);
        dialog.setUnitModel(unitListModel);
        ingredientListModel.setSelectedItem(Objects.isNull(recipeIngredientModel) ? null : recipeIngredientModel.ingredient());
        unitListModel.setSelectedItem(Objects.isNull(recipeIngredientModel) ? null : recipeIngredientModel.unit());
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
