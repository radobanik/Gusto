package gusto.APP.controller;

import gusto.APP.model.ComboBoxModelAdapter;
import gusto.APP.utils.ModelGenerator;
import gusto.APP.view.dialogs.FilterDialog;
import gusto.BL.models.CategoryModel;
import gusto.BL.models.IngredientModel;
import gusto.BL.models.RecipeFilterModel;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FilterDialogController extends EntityDialogController<RecipeFilterModel, FilterDialog> {
    private final RecipeFilterModel filterModel;
    private final ComboBoxModelAdapter<CategoryModel> categoryAdapter;
    private final Map<IngredientModel, JCheckBox> ingredients = new HashMap<>();

    public FilterDialogController(RecipeFilterModel filterModel) {
        super(new FilterDialog());
        this.filterModel = filterModel;

        List<CategoryModel> categoryList = new ArrayList<>(new ModelGenerator().getCategories());
        categoryList.add(0, null);

        DefaultListModel<CategoryModel> categoryListModel = new DefaultListModel<>();
        categoryListModel.addAll(categoryList);

        categoryAdapter = new ComboBoxModelAdapter<>(categoryListModel);
        categoryAdapter.setSelectedItem(null);
        dialog.setCategoriesModel(categoryAdapter);

        JButton clearFilterButton = new JButton("Cancel filter");
        clearFilterButton.addActionListener(this::clearFilter);
        super.addButton(clearFilterButton);

        List<IngredientModel> ingredientList = new ModelGenerator().getIngredients();
        for (int i = 0; i < ingredientList.size(); i++) {
            IngredientModel ingredient = ingredientList.get(i);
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

    public void clearFilter(ActionEvent event) {
        dialog.setPortionsFrom("");
        dialog.setPortionsTo("");
        dialog.setPreparationTimeFrom("");
        dialog.setPreparationTimeTo("");
        categoryAdapter.setSelectedItem(null);
    }
}
