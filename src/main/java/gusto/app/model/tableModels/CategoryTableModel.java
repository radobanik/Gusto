package gusto.app.model.tableModels;

import com.github.sviperll.result4j.Result;
import gusto.app.controller.CategoryDialogController;
import gusto.app.controller.ModelDialogController;
import gusto.app.model.Column;
import gusto.business.facades.CategoryFacadeImpl;
import gusto.business.facades.factories.interfaces.FacadeFactory;
import gusto.business.models.CategoryModel;

import javax.swing.*;
import java.util.ArrayList;
import java.util.List;

public class CategoryTableModel extends MainTableModel {

    private final List<Column<CategoryModel, ?>> columns = List.of(
            Column.readonly("Name", String.class, CategoryModel::name),
            Column.readonly("Color", String.class, CategoryModel::color)
    );
    private final CategoryFacadeImpl facade;
    private List<CategoryModel> categories;

    public CategoryTableModel(FacadeFactory facadeFactory) {
        this.facade = facadeFactory.createFacade(CategoryFacadeImpl.class);
        var categories = facade.getAll();
        if (categories.discardError().isPresent()) {
            this.categories = categories.discardError().get();
        } else {
            this.categories = new ArrayList<>();
        }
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
    public ModelDialogController<?, ?> getDialog(Object baseInstance, boolean blockedUpdate) {
        var instance = (CategoryModel) baseInstance;
        var controller = CategoryDialogController.build(blockedUpdate);
        if (instance != null) {
            controller.setModel(instance.id());
        }

        return controller;
    }

    @Override
    public Object getEntity(int row) {
        return categories.get(row);
    }

    @Override
    public void addRow(Object instance) {
        categories.add((CategoryModel) instance);
        fireTableRowsInserted(categories.size() - 1, categories.size() - 1);
    }

    @Override
    public void updateRow(int row, Object instance) {
        categories = facade.getAll().discardError().get();
        fireTableRowsUpdated(categories.size() - 1, categories.size() - 1);
    }

    @Override
    public void deleteRows(List<Object> instances, JFrame parentFrame) {
        for (Object o : instances) {
            CategoryModel instance = (CategoryModel) o;
            var response = facade.delete(instance.id());
            if (response.isError()) {
                var message = String.format(((Result.Error<Void, String>) response).error());
                JOptionPane.showMessageDialog(parentFrame, message, "Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
        }
        categories = facade.getAll().discardError().get();
        fireTableDataChanged();
    }

    @Override
    public void refresh() {
        categories = facade.getAll().discardError().get();
        fireTableDataChanged();
    }
}
