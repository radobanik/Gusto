package gusto.APP.controller;

import gusto.BL.models.CategoryModel;
import gusto.BL.models.IngredientModel;

import gusto.BL.models.RecipeFilterModel;
import gusto.APP.model.ComboBoxModelAdapter;
import gusto.APP.view.dialogs.FilterDialog;

import javax.swing.*;
import java.util.HashMap;
import java.util.Map;

public class FilterDialogController extends EntityDialogController<RecipeFilterModel, FilterDialog> {
    private final RecipeFilterModel filterModel;
    private final Map<IngredientModel, JCheckBox> ingredients = new HashMap<>();

    public FilterDialogController(RecipeFilterModel filterModel, ListModel<CategoryModel> categoryListModel, ListModel<IngredientModel> ingredientList) {
        super(new FilterDialog());
        this.filterModel = filterModel;
        ComboBoxModelAdapter<CategoryModel> categoryAdapter = new ComboBoxModelAdapter<>(categoryListModel);
        categoryAdapter.setSelectedItem(categoryListModel.getElementAt(0));
        dialog.setCategoriesModel(categoryAdapter);

        for (int i = 0; i < ingredientList.getSize(); i++) {
            IngredientModel ingredient = ingredientList.getElementAt(i);
            ingredients.put(ingredient, dialog.addIngredientCheckBox(ingredient));
        }
    }

    @Override
    public RecipeFilterModel getEntity() {
        return filterModel;
    }

    @Override
    public boolean validate() {
        return true;
    }
}
