package gusto.controller;

import gusto.DAL.entity.Category;
import gusto.DAL.entity.Ingredient;
import gusto.model.ComboBoxModelAdapter;
import gusto.model.Filter;
import gusto.view.dialogs.FilterDialog;

import javax.swing.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FilterDialogController extends EntityDialogController<Filter, FilterDialog> {
    private final Filter filter;
    private final Map<Ingredient, JCheckBox> ingredients = new HashMap<>();

    public FilterDialogController(Filter filter, ListModel<Category> categoryListModel, List<Ingredient> ingredientList) {
        super(new FilterDialog());
        this.filter = filter;
        ComboBoxModelAdapter<Category> categoryAdapter = new ComboBoxModelAdapter<>(categoryListModel);
        categoryAdapter.setSelectedItem(categoryListModel.getElementAt(0));
        dialog.setCategoriesModel(categoryAdapter);

        for (int i = 0; i < ingredientList.size(); i++) {
            Ingredient ingredient = ingredientList.get(i);
            ingredients.put(ingredient, dialog.addIngredientCheckBox(ingredient));
            System.out.println(String.format("added %d", i));
        }
    }

    @Override
    public Filter getEntity() {
        return new Filter();
    }

    @Override
    public boolean validate() {
        return true;
    }
}
