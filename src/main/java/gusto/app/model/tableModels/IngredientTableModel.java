package gusto.app.model.tableModels;

import gusto.app.controller.IngredientDialogController;
import gusto.app.controller.ModelDialogController;
import gusto.app.model.Column;
import gusto.app.utils.ModelGenerator;
import gusto.business.facades.IngredientFacadeImpl;
import gusto.business.facades.factories.interfaces.FacadeFactory;
import gusto.business.models.IngredientModel;

import javax.swing.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class IngredientTableModel extends MainTableModel {

    private final List<Column<IngredientModel, ?>> columns = List.of(
            Column.readonly("Name", String.class, IngredientModel::name),
            Column.readonly("Nutrition value", Integer.class, IngredientModel::kcal)
    );
    private final IngredientFacadeImpl facade;
    private List<IngredientModel> ingredients;

    public IngredientTableModel(FacadeFactory facadeFactory) {
        this.facade = facadeFactory.createFacade(IngredientFacadeImpl.class);
        var ingredients = facade.getAll();
        if (ingredients.discardError().isPresent()) {
            this.ingredients = ingredients.discardError().get();
        } else {
            this.ingredients = new ArrayList<>();
        }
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
        var controller = IngredientDialogController.build();
        if (instance != null) {
            controller.setModel(instance.id());
        }

        return controller;
    }

    @Override
    public Object getEntity(int row) {
        return ingredients.get(row);
    }

    public void addRow(Object instance) {
        ingredients.add((IngredientModel) instance);
        fireTableRowsInserted(ingredients.size() - 1, ingredients.size() - 1);
    }

    @Override
    public void updateRow(int row, Object instance) {
        ingredients = facade.getAll().discardError().get();
        fireTableRowsUpdated(row, row);
    }

    @Override
    public void deleteRows(List<Object> instances) {
        for (Object o : instances) {
            IngredientModel instance = (IngredientModel) o;
            var response = facade.delete(instance.id());
            if (response.isError()) {
                var message = String.format("Error deleting ingredient %s: %s", instance.name(), response);
                JOptionPane.showMessageDialog(null, message, "Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
        }
        Arrays.stream(instances.toArray()).forEach(instance -> facade.delete(((IngredientModel) instance).id()));
        ingredients = facade.getAll().discardError().get();
        fireTableDataChanged();
    }

    @Override
    public void refresh() {
        ingredients = facade.getAll().discardError().get();
        fireTableDataChanged();
    }
}
