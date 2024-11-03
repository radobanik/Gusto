package gusto.APP.renderers;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableCellRenderer;
import java.awt.*;

public abstract class ModelRenderer<T> implements ListCellRenderer<T>, TableCellRenderer {
    private final Class<T> elementType;

    protected ModelRenderer(Class<T> elementType) {
        this.elementType = elementType;
    }

    @Override
    public Component getListCellRendererComponent(JList<? extends T> list, T value, int index, boolean isSelected, boolean cellHasFocus) {
        var label = (JLabel) new DefaultListCellRenderer().getListCellRendererComponent(
                list, value, index, isSelected, cellHasFocus);
        updateListLabel(label, value, index);
        return label;
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
        var label = (JLabel) new DefaultTableCellRenderer().getTableCellRendererComponent(
                table, value, isSelected, hasFocus, row, column);
        label.setHorizontalAlignment(SwingConstants.CENTER);
        
        updateLabel(label, elementType.cast(value));
        return label;
    }

    protected abstract void updateLabel(JLabel label, T value);
    protected void updateListLabel(JLabel label, T value, int index) {
        updateLabel(label, value);
    }
}
