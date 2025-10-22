package gusto.app.model.tableModels;

import com.github.sviperll.result4j.Result;
import gusto.app.controller.ModelDialogController;
import gusto.app.controller.UnitDialogController;
import gusto.app.model.Column;
import gusto.business.facades.UnitFacadeImpl;
import gusto.business.facades.factories.interfaces.FacadeFactory;
import gusto.business.models.IngredientModel;
import gusto.business.models.UnitModel;

import javax.swing.*;
import java.util.ArrayList;
import java.util.List;

public class UnitTableModel extends MainTableModel {

    private final List<Column<UnitModel, ?>> columns = List.of(
            Column.readonly("Name", String.class, UnitModel::name),
            Column.readonly("Unit amount", Double.class, UnitModel::quantityBaseUnit),
            Column.readonly("Base unit", String.class, x -> x.baseUnit().getAbbreviation())
    );
    private final UnitFacadeImpl facade;
    private List<UnitModel> units;

    public UnitTableModel(FacadeFactory facadeFactory) {
        this.facade = facadeFactory.createFacade(UnitFacadeImpl.class);
        var units = facade.getAll();
        if (units.discardError().isPresent()) {
            this.units = units.discardError().get();
        } else {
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
    public ModelDialogController<?, ?> getDialog(Object baseInstance, boolean blockedUpdate) {
        var instance = (IngredientModel) baseInstance;
        var controller = UnitDialogController.build(blockedUpdate);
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
    public void deleteRows(List<Object> instances, JFrame parentFrame) {
        for (Object o : instances) {
            UnitModel instance = (UnitModel) o;
            if (instance.isBaseUnit()) {
                continue;
            }
            var response = facade.delete(instance.id());
            if (response.isError()) {
                var message = String.format(((Result.Error<Void, String>) response).error());
                JOptionPane.showMessageDialog(parentFrame, message, "Error", JOptionPane.WARNING_MESSAGE);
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
