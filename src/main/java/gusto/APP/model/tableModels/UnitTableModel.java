package gusto.APP.model.tableModels;

import gusto.APP.controller.ModelDialogController;
import gusto.APP.controller.UnitDialogController;
import gusto.APP.model.Column;
import gusto.APP.utils.ModelGenerator;
import gusto.business.facades.UnitFacade;
import gusto.business.facades.factories.interfaces.FacadeFactory;
import gusto.business.models.IngredientModel;
import gusto.business.models.UnitModel;
import gusto.common.enums.BaseUnit;

import javax.swing.*;
import java.util.ArrayList;
import java.util.List;

public class UnitTableModel extends MainTableModel {

    private final List<Column<UnitModel, ?>> columns = List.of(
            Column.readonly("Name", String.class, UnitModel::name),
            Column.readonly("Unit amount", Double.class, UnitModel::quantityBaseUnit),
            Column.readonly("Base unit", BaseUnit.class, UnitModel::baseUnit)
    );
    private List<UnitModel> units;
    private final UnitFacade facade;

    public UnitTableModel(FacadeFactory facadeFactory) {
        this.facade = facadeFactory.createFacade(UnitFacade.class);
        var units = facade.getAll();
        if (units.discardError().isPresent()) {
            this.units = units.discardError().get();
        }
        else {
            this.units = new ArrayList<>();
        }
    }

    @Override
    public int getRowCount() {
        return units.size();
    }

    @Override
    public int getColumnCount() {
        return columns.size();
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        UnitModel recipe = units.get(rowIndex);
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

    public UnitModel getUnit(int row) {
        return units.get(row);
    }

    @Override
    public ModelDialogController<?, ?> getDialog(ModelGenerator modelGenerator, Object baseInstance) {
        var instance = (IngredientModel) baseInstance;
        var controller = UnitDialogController.build();
        if (instance != null) {
            controller.setModel(instance.id());
        }

        return controller;
    }

    @Override
    public Object getEntity(int row) {
        return units.get(row);
    }

    @Override
    public void addRow(Object instance) {
        units.add((UnitModel) instance);
        fireTableRowsInserted(units.size() - 1, units.size() - 1);
    }

    @Override
    public void updateRow(int row, Object instance) {
        units = facade.getAll().discardError().get();
        fireTableRowsUpdated(row, row);
    }

    @Override
    public void deleteRows(List<Object> instances) {
        for (Object o : instances) {
            UnitModel instance = (UnitModel) o;
            if (instance.isBaseUnit()) {
                continue;
            }
            var response = facade.delete(instance.id());
            if (response.isError()) {
                var message = String.format("Error deleting unit %s: %s", instance.name(), response);
                JOptionPane.showMessageDialog(null, message, "Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
        }
        units = facade.getAll().discardError().get();
        fireTableDataChanged();
    }

    @Override
    public void refresh() {
        units = facade.getAll().discardError().get();
        fireTableDataChanged();
    }
}
