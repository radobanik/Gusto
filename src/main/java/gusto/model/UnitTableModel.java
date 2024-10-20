package gusto.model;

import gusto.BL.models.RecipeDetailModel;
import gusto.BL.models.UnitModel;
import gusto.COMMON.enums.BaseUnit;

import javax.swing.table.AbstractTableModel;
import java.util.List;

public class UnitTableModel extends AbstractTableModel {

    private List<UnitModel> units;
    private final List<Column<UnitModel, ?>> columns = List.of(
            new Column<>("Name", String.class, UnitModel::name),
            new Column<>("Base unit", BaseUnit.class, UnitModel::baseUnit),
            new Column<>("Base unit amount", Double.class, UnitModel::quantityBaseUnit)
    );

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
}
