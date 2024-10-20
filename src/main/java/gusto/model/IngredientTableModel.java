package gusto.model;

import gusto.BL.models.IngredientModel;

import javax.swing.table.AbstractTableModel;
import java.util.List;

public class IngredientTableModel extends AbstractTableModel {

    private List<IngredientModel> ingredients;
    private final List<Column<IngredientModel, ?>> columns = List.of(
            new Column<>("Name", String.class, IngredientModel::name),
            new Column<>("Nutrition value", Integer.class, IngredientModel::kcal)
    );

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

    public IngredientModel getingredient(int row) {
        return ingredients.get(row);
    }
}
