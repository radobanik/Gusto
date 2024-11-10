package gusto.APP.model.tableModels;

import gusto.APP.controller.IngredientDialogController;
import gusto.APP.controller.ModelDialogController;
import gusto.APP.controller.UnitDialogController;
import gusto.APP.model.Column;
import gusto.APP.utils.ModelGenerator;
import gusto.AppContext;
import gusto.BL.models.IngredientModel;
import gusto.BL.models.UnitModel;
import gusto.COMMON.enums.BaseUnit;

import java.util.List;

public class UnitTableModel extends MainTableModel {

    private final List<Column<UnitModel, ?>> columns = List.of(
            Column.readonly("Name", String.class, UnitModel::name),
            Column.readonly("Unit amount", Double.class, UnitModel::quantityBaseUnit),
            Column.readonly("Base unit", BaseUnit.class, UnitModel::baseUnit)
    );
    private final List<UnitModel> units;

    public UnitTableModel(List<UnitModel> units) {
        this.units = units;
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
        var controller = AppContext.getContext().getBean(UnitDialogController.class);
        if (instance != null) {
            controller.setModel(instance.id());
        }

        return controller;
    }

    @Override
    public Object getEntity(int row) {
        return units.get(row);
    }
}
