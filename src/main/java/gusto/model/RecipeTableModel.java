package gusto.model;

import gusto.BL.models.RecipeDetailModel;
import gusto.DAL.entity.CategoryEntity;
import gusto.DAL.entity.RecipeEntity;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class RecipeTableModel extends AbstractTableModel {

    private List<RecipeDetailModel> recipes;
    private final List<Column<RecipeDetailModel, ?>> columns = List.of(
            new Column<>("Name", String.class, RecipeDetailModel::name),
            new Column<>("Portions", Integer.class, RecipeDetailModel::portions)
    );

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
}
