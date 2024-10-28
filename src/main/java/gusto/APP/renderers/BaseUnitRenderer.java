package gusto.APP.renderers;

import javax.swing.*;

public class BaseUnitRenderer extends ModelRenderer<String> {

    public BaseUnitRenderer() {
        super(String.class);
    }

    @Override
    protected void updateLabel(JLabel label, String value) {

        label.setText(value.substring(0,1).toUpperCase() + value.substring(1).toLowerCase());
        label.setHorizontalAlignment(SwingConstants.CENTER);
    }
}
