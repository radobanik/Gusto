package gusto.APP.model.tableModels;

import gusto.APP.controller.ModelDialogController;
import gusto.APP.controller.RecipeDialogController;
import gusto.APP.model.Column;
import gusto.APP.utils.ModelGenerator;
import gusto.BL.facades.RecipeFacade;
import gusto.BL.facades.factories.interfaces.FacadeFactory;
import gusto.BL.models.*;

import javax.swing.*;
import java.util.ArrayList;
import java.util.List;

public class RecipeTableModel extends MainTableModel {

    private final List<Column<RecipeListModel, ?>> columns = List.of(
            Column.readonly("Name", String.class, RecipeListModel::name),
            Column.readonly("Preparation time", Integer.class, RecipeListModel::preparationTime),
            Column.readonly("Portions", Integer.class, RecipeListModel::portions),
            Column.readonly("Category", CategoryModel.class, RecipeListModel::category)
    );
    private final List<RecipeListModel> recipes;

    public RecipeTableModel(FacadeFactory facadeFactory) {
        var recipes = facadeFactory.createFacade(RecipeFacade.class).getAll();
        if (recipes.discardError().isPresent()) {
            this.recipes = recipes.discardError().get();
        }
        else {
            this.recipes = new ArrayList<>();
        }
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
        RecipeListModel recipe = recipes.get(rowIndex);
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

    public RecipeListModel getRecipe(int row) {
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
        var controller = RecipeDialogController.build();
        if (instance != null) {
            controller.setModel(instance.id());
        }

        return controller;
    }

    @Override
    public Object getEntity(int row) {
        return recipes.get(row);
    }

    @Override
    public void addRow(Object instance) {
        recipes.add((RecipeListModel) instance);
        fireTableCellUpdated(recipes.size() - 1, recipes.size() - 1);
    }

    @Override
    public void updateRow(int row, Object instance) {
        recipes.set(row, (RecipeListModel) instance);
        fireTableCellUpdated(recipes.size() - 1, recipes.size() - 1);
    }
}
