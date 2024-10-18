package gusto.renderers;

import gusto.DAL.entity.Unit;

import javax.swing.*;
import java.awt.*;

public class UnitComboBoxRenderer implements ListCellRenderer<Unit> {

    @Override
    public Component getListCellRendererComponent(JList<? extends Unit> list, Unit value, int index, boolean isSelected, boolean cellHasFocus) {
        JLabel label = (JLabel) new DefaultListCellRenderer().getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
        label.setText(String.format("%s, %.2f %s", value.getName(), value.getQuantityBaseUnit(), value.getBaseUnit().getAbbreviation()));
        return label;
    }
}
