package gusto.APP.model.tableModels;

import gusto.APP.controller.EntityDialogController;
import gusto.APP.controller.UnitDialogController;
import gusto.APP.model.Column;
import gusto.APP.utils.ModelGenerator;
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
    public EntityDialogController<?, ?> getDialog(ModelGenerator modelGenerator, Object baseInstance) {
        var newId = modelGenerator.getUnits().size();
        var instance = (UnitModel) baseInstance;
        if (baseInstance == null) {
            instance = new UnitModel(newId, "", BaseUnit.GRAM, 0, false);
        }
        return new UnitDialogController(instance);
    }

    @Override
    public Object getEntity(int row) {
        return units.get(row);
    }
}
