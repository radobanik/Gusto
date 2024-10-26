package gusto.APP.renderers;

import gusto.BL.models.StatisticsListModel;

import javax.swing.*;
import java.awt.*;
import java.text.DecimalFormat;

public class PercentageRenderer extends BaseRenderer<Double> {
    public PercentageRenderer() {
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
        var label =  (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
        var format = new DecimalFormat("0.##");
        label.setText(format.format((double)value) + " %");
        return label;
    }
}
