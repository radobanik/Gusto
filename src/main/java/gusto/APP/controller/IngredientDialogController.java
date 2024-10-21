package gusto.APP.controller;

import gusto.BL.models.IngredientModel;
import gusto.APP.view.dialogs.IngredientDialog;

public class IngredientDialogController extends EntityDialogController<IngredientModel, IngredientDialog> {
    private final IngredientModel ingredientModel;

    public IngredientDialogController(IngredientModel ingredientModel) {
        super(new IngredientDialog());
        this.ingredientModel = ingredientModel;
        if (ingredientModel != null) {
            dialog.setName(ingredientModel.name());
            dialog.setNutritionValue(ingredientModel.kcal());
        }
    }

    @Override
    public IngredientModel getEntity() {
        return ingredientModel;
    }

    @Override
    public boolean validate() {
        return !dialog.getName().isEmpty();
    }
}
