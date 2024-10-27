package gusto.APP.model;

import gusto.BL.models.IngredientModel;
import gusto.BL.models.RecipeIngredientModel;
import gusto.BL.models.UnitModel;

import javax.swing.table.AbstractTableModel;
import javax.swing.table.TableModel;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class RecipeIngredientsTableModel extends AbstractTableModel implements TableModel {
    private final List<RecipeIngredientModel> recipeIngredients;
    private final List<Column<RecipeIngredientModel, ?>> columns = List.of(
            new Column<>("Name", String.class, recipeIngredient -> recipeIngredient.ingredient().name()),
            new Column<>("Quantity", Double.class, RecipeIngredientModel::quantity),
            new Column<>("Unit", UnitModel.class, RecipeIngredientModel::unit)
    );

    public RecipeIngredientsTableModel(Collection<RecipeIngredientModel> ingredients) {
        this.recipeIngredients = new ArrayList<>(ingredients);
    }

    @Override
    public int getRowCount() {
        return recipeIngredients.size();
    }

    @Override
    public int getColumnCount() {
        return columns.size();
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        var ingredient = recipeIngredients.get(rowIndex);
        return columns.get(columnIndex).getValue(ingredient);
    }

    @Override
    public String getColumnName(int columnIndex) {
        return columns.get(columnIndex).getName();
    }

    @Override
    public Class<?> getColumnClass(int columnIndex) {
        return columns.get(columnIndex).getColumnType();
    }

    @Override
    public boolean isCellEditable(int rowIndex, int columnIndex) {
        return false;
    }

    public void deleteRow(int rowIndex) {
        recipeIngredients.remove(rowIndex);
        fireTableRowsDeleted(rowIndex, rowIndex);
    }

    public void addRow(RecipeIngredientModel ingredient) {
        int newRowIndex = recipeIngredients.size();
        recipeIngredients.add(ingredient);
        fireTableRowsInserted(newRowIndex, newRowIndex);
    }

    public void updateRow(RecipeIngredientModel ingredient) {
        int rowIndex = recipeIngredients.indexOf(ingredient);
        fireTableRowsUpdated(rowIndex, rowIndex);
    }

    public RecipeIngredientModel getEntity(int rowIndex) {
        return recipeIngredients.get(rowIndex);
    }
}
