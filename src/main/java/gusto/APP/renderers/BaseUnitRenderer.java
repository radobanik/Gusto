package gusto.APP.renderers;

import gusto.COMMON.enums.BaseUnit;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableCellRenderer;
import java.awt.*;

public class BaseUnitRenderer extends BaseRenderer<String> {

    public BaseUnitRenderer() {
        super.setOpaque(true);
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
        var label = (JLabel) new DefaultTableCellRenderer().getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
        var baseUnitName = ((BaseUnit) value).name();

        label.setText(baseUnitName.substring(0,1).toUpperCase() + baseUnitName.substring(1).toLowerCase());
        label.setHorizontalAlignment(SwingConstants.CENTER);
        return label;
    }
}
