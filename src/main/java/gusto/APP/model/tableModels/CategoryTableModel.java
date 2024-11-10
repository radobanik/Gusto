package gusto.APP.model.tableModels;

import gusto.APP.controller.CategoryDialogController;
import gusto.APP.controller.IngredientDialogController;
import gusto.APP.controller.ModelDialogController;
import gusto.APP.model.Column;
import gusto.APP.utils.ModelGenerator;
import gusto.AppContext;
import gusto.BL.models.CategoryModel;
import gusto.BL.models.IngredientModel;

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
    public ModelDialogController<?, ?> getDialog(ModelGenerator modelGenerator, Object baseInstance) {
        var instance = (CategoryModel) baseInstance;
        var controller = AppContext.getContext().getBean(CategoryDialogController.class);
        if (instance != null) {
            controller.setModel(instance.id());
        }

        return controller;
    }

    @Override
    public Object getEntity(int row) {
        return categories.get(row);
    }
}
