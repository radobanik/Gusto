package gusto.app.renderers;

import gusto.app.utils.utils;

import javax.swing.*;
import java.awt.*;

public class CategoryBaseRenderer<E> extends ModelRenderer<E> {

    public CategoryBaseRenderer(Class<E> clazz) {

        super(clazz);
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
        var label = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

        var color = utils.hexToColorConvertor(table.getModel().getValueAt(table.convertRowIndexToModel(row), 0).toString());
        var lowOpacityColor = new Color(color.getRed(), color.getGreen(), color.getBlue(), 80);

        label.setBackground(lowOpacityColor);

        return label;
    }

    @Override
    protected void updateLabel(JLabel label, E value) {
    }
}
