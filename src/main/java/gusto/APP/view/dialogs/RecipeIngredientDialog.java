package gusto.APP.view.dialogs;

import gusto.APP.controller.ActionContainer;
import gusto.APP.renderers.IngredientRenderer;
import gusto.APP.renderers.UnitRenderer;
import gusto.BL.models.IngredientModel;
import gusto.BL.models.UnitModel;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import java.awt.*;

public class RecipeIngredientDialog extends EntityDialog {
    private final JPanel panel = new JPanel(new MigLayout());
    private final JComboBox<IngredientModel> ingredient = new JComboBox<>();
    private final JTextField ingredientQuantity = new JTextField();
    private final JComboBox<UnitModel> unit = new JComboBox<>();
    private final ActionContainer add = new ActionContainer("+");

    public RecipeIngredientDialog() {
        setSize(new Dimension(300, 300));

        panel.add(new JLabel("Ingredient:"), "grow");
        panel.add(ingredient, "grow, wmin 150lp");
        panel.add(new JButton(add), "wrap");
        ingredient.setRenderer(new IngredientRenderer());

        panel.add(new JLabel("Quantity:"), "grow");
        panel.add(ingredientQuantity, "grow, wmin 150lp");
        panel.add(unit, "grow, wmin 200lp");
        unit.setRenderer(new UnitRenderer());

        add(panel);
    }

    public void setIngredientModel(ComboBoxModel<IngredientModel> ingredientModel) {
        ingredient.setModel(ingredientModel);
    }

    public String getQuantity() {
        return ingredientQuantity.getText();
    }

    public void setQuantity(double quantity) {
        ingredientQuantity.setText(Double.toString(quantity));
    }

    public void setUnitModel(ComboBoxModel<UnitModel> unitModel) {

        unit.setModel(unitModel);
    }

    public void setAddAction(Action action) {
        add.setAction(action);
    }
}
