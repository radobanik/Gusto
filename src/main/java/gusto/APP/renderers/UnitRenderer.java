package gusto.APP.renderers;

import gusto.BL.models.UnitModel;

import javax.swing.*;

public class UnitRenderer extends ModelRenderer<UnitModel> {

    public UnitRenderer() {
        super(UnitModel.class);
    }

    @Override
    protected void updateLabel(JLabel label, UnitModel unit) {
        if (unit == null) {
            label.setText("---");
        } else {
            label.setText(String.format("%s - %.2f %s", unit.name(), unit.quantityBaseUnit(), unit.baseUnit().getAbbreviation()));
        }
    }
}
