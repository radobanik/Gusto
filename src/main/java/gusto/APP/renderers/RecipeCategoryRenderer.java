package gusto.APP.renderers;

import gusto.APP.utils.utils;
import gusto.business.models.CategoryModel;

import javax.swing.*;

import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableCellRenderer;
import java.awt.*;

public class RecipeCategoryRenderer extends JLabel implements TableCellRenderer {

    public RecipeCategoryRenderer() {
        setOpaque(true);
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
        var label = (JLabel) new DefaultTableCellRenderer().getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

        CategoryModel category = (CategoryModel) value;
        label.setText(category.name());
        label.setHorizontalAlignment(SwingConstants.CENTER);
        if (!isSelected) {
            label.setBackground(utils.hexToColorConvertor(category.color()));
            label.setForeground(utils.getGoodForegroundColor(utils.hexToColorConvertor(category.color())));
        }
        return label;
    }
}
