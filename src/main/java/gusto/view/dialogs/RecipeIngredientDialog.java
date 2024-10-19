package gusto.view.dialogs;

import gusto.DAL.entity.Unit;
import gusto.renderers.UnitComboBoxRenderer;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import java.awt.*;

public class RecipeIngredientDialog extends EntityDialog {
    private final JPanel panel = new JPanel(new MigLayout());
    private final JTextField ingredientName = new JTextField();
    private final JTextField ingredientQuantity = new JTextField();
    private final JComboBox<Unit> unitsComboBox = new JComboBox<>();

    public RecipeIngredientDialog() {
        setSize(new Dimension(300, 300));

        panel.add(new JLabel("Name:"), "grow");
        panel.add(ingredientName, "grow, wmin 150lp, wrap");

        panel.add(new JLabel("Quantity:"), "grow");
        panel.add(ingredientQuantity, "grow, wmin 150lp");
        panel.add(unitsComboBox, "grow, wmin 200lp");
        unitsComboBox.setRenderer(new UnitComboBoxRenderer());

        add(panel);
    }

    public String getName() {
        return ingredientName.getText();
    }

    public void setName(String name) {
        ingredientName.setText(name);
    }

    public String getQuantity() {
        return ingredientQuantity.getText();
    }

    public void setQuantity(double quantity) {
        ingredientQuantity.setText(Double.toString(quantity));
    }

    public void setIngredientQuantityWarning(boolean isWarning) {
        ingredientQuantity.setBackground(isWarning ? Color.PINK : Color.WHITE);
    }

    public void setComboBox(ComboBoxModel<Unit> unitModel) {
        unitsComboBox.setModel(unitModel);
    }
}
