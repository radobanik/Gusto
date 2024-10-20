package gusto.renderers;

import gusto.DAL.entity.Unit;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableCellRenderer;
import java.awt.*;

public class UnitComboBoxRenderer implements ListCellRenderer<Unit>, TableCellRenderer {

    @Override
    public Component getListCellRendererComponent(JList<? extends Unit> list, Unit value, int index, boolean isSelected, boolean cellHasFocus) {
        JLabel label = (JLabel) new DefaultListCellRenderer().getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
        label.setText(String.format("%s, %.2f %s", value.getName(), value.getQuantityBaseUnit(), value.getBaseUnit().getAbbreviation()));
        return label;
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
        JLabel label = (JLabel) new DefaultTableCellRenderer().getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
        Unit unit = (Unit) value;
        label.setText(String.format("%s, %.2f %s", unit.getName(), unit.getQuantityBaseUnit(), unit.getBaseUnit().getAbbreviation()));
        return label;
    }
}
