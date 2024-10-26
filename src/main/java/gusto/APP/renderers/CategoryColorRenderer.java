package gusto.APP.renderers;

import gusto.APP.utils.utils;

import javax.swing.*;
import javax.swing.table.TableCellRenderer;
import java.awt.*;

public class CategoryColorRenderer extends JLabel implements TableCellRenderer {

    public CategoryColorRenderer() {
        super.setOpaque(true);
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
        this.setBackground(utils.hexToColorConvertor(value.toString()));
        return this;
    }
}
