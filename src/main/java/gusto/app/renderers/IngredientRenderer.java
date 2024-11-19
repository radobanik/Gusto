package gusto.app.renderers;

import gusto.app.model.ListHover;
import gusto.business.models.IngredientModel;

import javax.swing.*;
import java.awt.*;

public class IngredientRenderer extends ModelRenderer<IngredientModel> {
    private ListHover hover = null;

    public IngredientRenderer() {
        super(IngredientModel.class);
    }

    public IngredientRenderer(ListHover hover) {
        super(IngredientModel.class);
        this.hover = hover;
    }

    @Override
    protected void updateLabel(JLabel label, IngredientModel value) {
        if (value == null) {
            label.setText("---");
        } else {
            label.setText(String.format("%s, %d kcal", value.name(), value.kcal()));
        }
    }

    @Override
    protected void updateListLabel(JLabel label, IngredientModel value, int index) {
        updateLabel(label, value);
        if (hover != null) {
            if (hover.getHoverIndex() == index) {
                label.setBackground(Color.LIGHT_GRAY);
            } else {
                label.setBackground(Color.WHITE);
            }
        }
    }
}
