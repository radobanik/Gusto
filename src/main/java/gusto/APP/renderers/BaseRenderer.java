package gusto.APP.renderers;


import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableCellRenderer;
import java.awt.*;

/**
 * Base renderer with center alignment for all cells in tables.
 * @param <E> Object with implemented 'toString()' method.
 */
public class BaseRenderer<E> extends JLabel implements TableCellRenderer {


    public BaseRenderer() {
        super.setOpaque(true);
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
        var label = (JLabel) new DefaultTableCellRenderer().getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

        label.setHorizontalAlignment(SwingConstants.CENTER);
        return label;
    }
}
