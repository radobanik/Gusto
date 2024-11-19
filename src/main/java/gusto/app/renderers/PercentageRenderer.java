package gusto.app.renderers;

import javax.swing.*;
import java.awt.*;
import java.text.DecimalFormat;

public class PercentageRenderer extends CategoryBaseRenderer<Double> {
    public PercentageRenderer() {
        super(Double.class);
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
        var label = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
        var format = new DecimalFormat("0.##");
        label.setText(format.format((double) value) + " %");
        return label;
    }
}
