package gusto.APP.model.tableModels;

import gusto.APP.controller.EntityDialogController;
import gusto.APP.controller.RecipeDialogController;
import gusto.APP.model.Column;
import gusto.APP.utils.ModelGenerator;
import gusto.BL.models.CategoryModel;
import gusto.BL.models.IngredientModel;
import gusto.BL.models.RecipeDetailModel;
import gusto.BL.models.UnitModel;

import javax.swing.*;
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
    public EntityDialogController<?, ?> getDialog(ModelGenerator modelGenerator, Object baseInstance) {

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
        if (baseInstance == null) {
            var newId = modelGenerator.getRecipes().size();
            instance = new RecipeDetailModel(newId, "", List.of(), new CategoryModel(lmcategory.size(), "", "#ffffffff"), "", "", 0, 0);
        }


        return new RecipeDialogController(instance, lmcategory, lmIngredients, lmUnits);
    }

    @Override
    public Object getEntity(int row) {
        return recipes.get(row);
    }
}
