package gusto.APP.renderers;

import gusto.BL.models.IngredientModel;

import javax.swing.*;

public class IngredientRenderer extends ModelRenderer<IngredientModel> {
    public IngredientRenderer() {
        super(IngredientModel.class);
    }
    @Override
    protected void updateLabel(JLabel label, IngredientModel value) {
        if (value == null) {
            label.setText("---");
        }
        else {
            label.setText(String.format("%s, %d kcal", value.name(), value.kcal()));
        }
    }
}
