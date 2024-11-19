package gusto.app.renderers;

import javax.swing.*;

public class IngredientNutritionValueRenderer<Integer> extends BaseRenderer<Integer> {
    public IngredientNutritionValueRenderer(Class<Integer> clazz) {
        super(clazz);
    }

    @Override
    protected void updateLabel(JLabel label, Integer value) {
        label.setText(value.toString() + " kcal");
    }
}
