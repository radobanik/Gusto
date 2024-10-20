package gusto.renderers;

import gusto.DAL.entity.Category;
import gusto.DAL.entity.Unit;
import gusto.utils.utils;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableCellRenderer;
import java.awt.*;

public class CategoryComboBoxRenderer implements ListCellRenderer<Category>, TableCellRenderer {

    @Override
    public Component getListCellRendererComponent(JList<? extends Category> list, Category value, int index, boolean isSelected, boolean cellHasFocus) {
        JLabel label = (JLabel) new DefaultListCellRenderer().getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
        label.setText(String.format("%s", value.getName()));
        return label;
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
        JLabel label = (JLabel) new DefaultTableCellRenderer().getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
        Category category = (Category) value;
        label.setText(String.format("%s", category.getName()));
        return label;
    }
}
