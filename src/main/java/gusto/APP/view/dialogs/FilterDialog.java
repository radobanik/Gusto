package gusto.APP.view.dialogs;

import gusto.APP.controller.ActionContainer;
import gusto.APP.renderers.CategoryRenderer;
import gusto.BL.models.CategoryModel;
import gusto.BL.models.IngredientModel;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import java.awt.*;

public class FilterDialog extends EntityDialog {
    private final JPanel panel = new JPanel(new MigLayout());
    private final JPanel ingredients = new JPanel();
    private final JComboBox<CategoryModel> categories = new JComboBox<>();
    private final JTextField portionsFrom = new JTextField();
    private final JTextField portionsTo = new JTextField();
    private final JTextField timeFrom = new JTextField();
    private final JTextField timeTo = new JTextField();

    public FilterDialog() {
        JPanel innerPanel = new JPanel(new MigLayout());
        innerPanel.add(new JLabel("Ingredients:"), "grow, wrap");
        JScrollPane scrollPane = new JScrollPane(ingredients);
        ingredients.setLayout(new BoxLayout(ingredients, BoxLayout.Y_AXIS));
        innerPanel.add(scrollPane, "grow, w 150!, h 200!");
        panel.add(innerPanel, "aligny top");

        innerPanel = new JPanel(new MigLayout());
        innerPanel.add(new JLabel("Category:"), "grow, aligny top");
        innerPanel.add(categories, "wrap, wmin 150lp, grow");
        categories.setRenderer(new CategoryRenderer());

        innerPanel.add(new JSeparator(SwingConstants.HORIZONTAL), "wrap, h 20!");

        innerPanel.add(new JLabel("Portions from:"), "grow");
        innerPanel.add(portionsFrom, "wrap, w 70!, grow");
        innerPanel.add(new JLabel("Portions to:"), "grow");
        innerPanel.add(portionsTo, "wrap, w 70!, grow");

        innerPanel.add(new JSeparator(SwingConstants.HORIZONTAL), "wrap, h 20!");

        innerPanel.add(new JLabel("Time from(minutes):"), "grow");
        innerPanel.add(timeFrom, "wrap, w 70!, grow");
        innerPanel.add(new JLabel("Time to(minutes):"), "grow");
        innerPanel.add(timeTo, "wrap, w 70!, grow, wrap");

        panel.add(innerPanel, "aligny top");

        add(panel);
    }

    public void setCategoriesModel(ComboBoxModel<CategoryModel> categoryComboBoxModel) {
        categories.setModel(categoryComboBoxModel);
    }

    public JCheckBox addIngredientCheckBox(IngredientModel ingredient) {
        JCheckBox checkBox = new JCheckBox(ingredient.name());
        ingredients.add(checkBox);
        return checkBox;
    }

    public String getPortionsFrom() {
        return portionsFrom.getText();
    }

    public String getPortionsTo() {
        return portionsTo.getText();
    }

    public void setPortionsFrom(String from) {
        portionsFrom.setText(from);
    }

    public void setPortionsTo(String to) {
        portionsTo.setText(to);
    }

    public String getPreparationTimeFrom() {
        return timeFrom.getText();
    }

    public String getPreparationTimeTo() {
        return timeTo.getText();
    }

    public void setPreparationTimeFrom(String from) {
        timeFrom.setText(from);
    }

    public void setPreparationTimeTo(String to) {
        timeTo.setText(to);
    }
}
