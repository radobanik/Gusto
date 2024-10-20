package gusto.view.dialogs;

import gusto.DAL.entity.Unit;
import gusto.renderers.UnitComboBoxRenderer;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import java.awt.*;

public class IngredientDialog extends EntityDialog {
    private final JPanel panel = new JPanel(new MigLayout());
    private final JTextField name = new JTextField();
    private final JSpinner nutritionValue = new JSpinner(new SpinnerNumberModel(0, 0, Integer.MAX_VALUE, 1));

    public IngredientDialog() {
        setSize(new Dimension(300, 300));

        panel.add(new JLabel("Name:"), "grow");
        panel.add(name, "grow, wmin 150lp, wrap");

        panel.add(new JLabel("Nutrition value:"), "grow");
        panel.add(nutritionValue, "grow, wmin 150lp");

        add(panel);
    }

    public String getName() {
        return name.getText();
    }

    public void setName(String name) {

        this.name.setText(name);
    }

    public String getNutritionValue() {
        return nutritionValue.getText();
    }

    public void setNutritionValue(double quantity) {
        nutritionValue.setText(Double.toString(quantity));

        JSpinner spinner = new JSpinner(new SpinnerNumberModel());
        ((SpinnerNumberModel) spinner.getModel()).

    }
}
