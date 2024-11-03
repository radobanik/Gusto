package gusto.APP.model.tableModels;

import gusto.APP.controller.EntityDialogController;
import gusto.APP.controller.IngredientDialogController;
import gusto.APP.model.Column;
import gusto.APP.utils.ModelGenerator;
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
    public EntityDialogController<?, ?> getDialog(ModelGenerator modelGenerator, Object baseInstance) {
        var newId = modelGenerator.getIngredients().size();
        var instance = (IngredientModel) baseInstance;
        if (instance == null) {
            instance = new IngredientModel(newId, "", 0);
        }
        return new IngredientDialogController(instance);
    }

    @Override
    public Object getEntity(int row) {
        return ingredients.get(row);
    }
}
