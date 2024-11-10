package gusto.APP.model.tableModels;

import gusto.APP.controller.ModelDialogController;
import gusto.APP.controller.IngredientDialogController;
import gusto.APP.model.Column;
import gusto.APP.utils.ModelGenerator;
import gusto.AppContext;
import gusto.BL.models.IngredientModel;

import java.util.List;

public class IngredientTableModel extends MainTableModel {

    private final List<Column<IngredientModel, ?>> columns = List.of(
            Column.readonly("Name", String.class, IngredientModel::name),
            Column.readonly("Nutrition value", Integer.class, IngredientModel::kcal)
    );
    private final List<IngredientModel> ingredients;

    public IngredientTableModel(List<IngredientModel> ingredients) {
        this.ingredients = ingredients;
    }

    @Override
    public int getRowCount() {
        return ingredients.size();
    }

    @Override
    public int getColumnCount() {
        return columns.size();
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        IngredientModel recipe = ingredients.get(rowIndex);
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

    @Override
    public ModelDialogController<?, ?> getDialog(ModelGenerator modelGenerator, Object baseInstance) {
        var instance = (IngredientModel) baseInstance;
        var controller = AppContext.getContext().getBean(IngredientDialogController.class);
        if (instance != null) {
            controller.setModel(instance.id());
        }

        return controller;
    }

    @Override
    public Object getEntity(int row) {
        return ingredients.get(row);
    }
}
