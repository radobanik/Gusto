package gusto.app.view.dialogs;

import gusto.app.utils.NumberOnlyFilter;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import javax.swing.text.AbstractDocument;
import javax.swing.text.NumberFormatter;
import java.awt.event.*;
import java.text.NumberFormat;

public class IngredientDialog extends EntityDialog {
    private final JTextField name = new JTextField();
    private JTextField nutritionValue = new JTextField();

    public IngredientDialog() {
        JPanel panel = new JPanel(new MigLayout());
        panel.add(new JLabel("Name: *"), "grow");
        panel.add(name, "grow, wmin 150lp, wrap");


        panel.add(new JLabel("Nutrition value: *"), "grow");
        panel.add(nutritionValue, "grow, wmin 150lp");
        ((AbstractDocument) nutritionValue.getDocument()).setDocumentFilter(new NumberOnlyFilter(false));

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

    public void setNutritionValue(int nutritionValue) {
        this.nutritionValue.setText(Integer.toString(nutritionValue));
    }
}
