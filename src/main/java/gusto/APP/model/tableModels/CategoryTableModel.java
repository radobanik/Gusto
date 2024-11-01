package gusto.APP.model.tableModels;

import gusto.APP.controller.CategoryDialogController;
import gusto.APP.controller.EntityDialogController;
import gusto.APP.model.Column;
import gusto.APP.utils.ModelGenerator;
import gusto.BL.models.CategoryModel;

import java.util.List;

public class CategoryTableModel extends MainTableModel {

    private final List<Column<CategoryModel, ?>> columns = List.of(
            Column.readonly("Name", String.class, CategoryModel::name),
            Column.readonly("Color", String.class, CategoryModel::color)
    );
    private final List<CategoryModel> categories;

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

    @Override
    public EntityDialogController<?, ?> getDialog(ModelGenerator modelGenerator, Object baseInstance) {
        var newId = modelGenerator.getCategories().size();
        var instance = (CategoryModel) baseInstance;
        if (instance == null) {
            instance = new CategoryModel(newId, "", "#FFFFFF");
        }
        return new CategoryDialogController(instance);
    }

    @Override
    public Object getEntity(int row) {
        return categories.get(row);
    }
}
