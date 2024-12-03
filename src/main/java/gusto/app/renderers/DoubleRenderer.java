package gusto.app.renderers;

import javax.swing.*;
import java.text.DecimalFormat;

public class DoubleRenderer extends ModelRenderer<Double> {
    public DoubleRenderer() {
        super(Double.class);
    }

    @Override
    protected void updateLabel(JLabel label, Double value) {
        var format = new DecimalFormat("###,##0.##");
        label.setText(format.format((double) value));
    }
}
