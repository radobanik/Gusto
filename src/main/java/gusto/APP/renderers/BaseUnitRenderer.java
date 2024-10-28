package gusto.APP.renderers;

import gusto.BL.models.CategoryModel;
import gusto.COMMON.enums.BaseUnit;

import javax.swing.*;

public class BaseUnitRenderer extends ModelRenderer<BaseUnit> {
    public BaseUnitRenderer() {
        super(BaseUnit.class);
    }
    @Override
    protected void updateLabel(JLabel label, BaseUnit value) {
        label.setText(value.getAbbreviation());
    }
}
