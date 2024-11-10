package gusto.APP.model.tableModels;

import gusto.APP.controller.ModelDialogController;
import gusto.APP.controller.RecipeDetailDialogController;
import gusto.APP.controller.RecipeDialogController;
import gusto.APP.model.Column;
import gusto.APP.utils.ModelGenerator;
import gusto.AppContext;
import gusto.BL.models.*;

import javax.swing.*;
import java.time.LocalDateTime;
import java.util.List;

public class RecipeTableModel extends MainTableModel {

    private final List<Column<RecipeDetailModel, ?>> columns = List.of(
            Column.readonly("Name", String.class, RecipeDetailModel::name),
            Column.readonly("Preparation time", Integer.class, RecipeDetailModel::preparationTime),
            Column.readonly("Portions", Integer.class, RecipeDetailModel::portions),
            Column.readonly("Category", CategoryModel.class, RecipeDetailModel::category)
    );
    private final List<RecipeDetailModel> recipes;

    public RecipeTableModel(List<RecipeDetailModel> recipes) {
        this.recipes = recipes;
    }

    @Override
    public int getRowCount() {
        return recipes.size();
    }

    @Override
    public int getColumnCount() {
        return columns.size();
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        RecipeDetailModel recipe = recipes.get(rowIndex);
        return columns.get(columnIndex).getValue(recipe);
    }

    @Override
    public String getColumnName(int column) {
        return columns.get(column).getName();
    }

    @Override
    public Class<?> getColumnClass(int column) {
        return columns.get(column).getColumnType();
    }

    public RecipeDetailModel getRecipe(int row) {
        return recipes.get(row);
    }

    @Override
    public ModelDialogController<?, ?> getDialog(ModelGenerator modelGenerator, Object baseInstance) {

        var lmcategory = new DefaultListModel<CategoryModel>();
        for (var category : modelGenerator.getCategories()) {
            lmcategory.addElement(category);
        }

        var lmIngredients = new DefaultListModel<IngredientModel>();
        for (var ingredient : modelGenerator.getIngredients()) {
            lmIngredients.addElement(ingredient);
        }

        var lmUnits = new DefaultListModel<UnitModel>();
        for (var unit : modelGenerator.getUnits()) {
            lmUnits.addElement(unit);
        }

        var instance = (RecipeDetailModel) baseInstance;
        var controller = AppContext.getContext().getBean(RecipeDialogController.class);
        if (instance != null) {
            controller.setModel(instance.id());
        }

        return controller;
    }

    @Override
    public Object getEntity(int row) {
        return recipes.get(row);
    }
}
