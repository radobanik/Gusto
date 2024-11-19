package gusto.app.renderers;

import gusto.common.enums.BaseUnit;

import javax.swing.*;

public class BaseUnitRenderer extends ModelRenderer<BaseUnit> {
    private final boolean fullname;

    public BaseUnitRenderer(boolean fullname) {
        super(BaseUnit.class);
        this.fullname = fullname;
    }

    @Override
    protected void updateLabel(JLabel label, BaseUnit value) {
        if (fullname) {
            label.setText(value.name().substring(0, 1).toUpperCase() + value.name().substring(1).toLowerCase());
        } else {
            label.setText(value.getAbbreviation());
        }
    }
}
