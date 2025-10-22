package gusto.app.renderers;

import gusto.business.models.UnitModel;

import javax.swing.*;

public class UnitRenderer extends ModelRenderer<UnitModel> {
    private final boolean convertToBase;

    public UnitRenderer(boolean convertToBase) {
        super(UnitModel.class);
        this.convertToBase = convertToBase;
    }

    @Override
    protected void updateLabel(JLabel label, UnitModel unit) {
        if (unit == null) {
            label.setText("---");
        } else {
            label.setText(convertToBase ? unit.baseUnit().capitalizedName() : unit.name());
        }
    }
}
