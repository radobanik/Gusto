package gusto.model;

import gusto.BL.models.CategoryModel;

import javax.swing.table.AbstractTableModel;
import java.util.List;

public class CategoryTableModel extends AbstractTableModel {

    private List<CategoryModel> categories;
    private final List<Column<CategoryModel, ?>> columns = List.of(
            new Column<>("Name", String.class, CategoryModel::name)
    );

    public CategoryTableModel(List<CategoryModel> categories) {
        this.categories = categories;
    }

    @Override
    public int getRowCount() {
        return categories.size();
    }

    @Override
    public int getColumnCount() {
        return columns.size();
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        CategoryModel recipe = categories.get(rowIndex);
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

    public CategoryModel getCategory(int row) {
        return categories.get(row);
    }
}
