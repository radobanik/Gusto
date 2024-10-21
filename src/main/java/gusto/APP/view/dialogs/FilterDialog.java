package gusto.APP.view.dialogs;

import gusto.BL.models.CategoryModel;
import gusto.BL.models.IngredientModel;
import gusto.APP.renderers.CategoryRenderer;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import java.awt.*;

public class FilterDialog extends EntityDialog {
    private final JPanel panel = new JPanel(new MigLayout());
    private final JPanel ingredients = new JPanel();
    private final JComboBox<CategoryModel> categories = new JComboBox<>();
    private final JSpinner portionsFrom = new JSpinner(new SpinnerNumberModel(0, 0, Integer.MAX_VALUE, 1));
    private final JSpinner portionsTo = new JSpinner(new SpinnerNumberModel(0, 0, Integer.MAX_VALUE, 1));
    private final JSpinner timeFrom = new JSpinner(new SpinnerNumberModel(0, 0, Integer.MAX_VALUE, 1));
    private final JSpinner timeTo = new JSpinner(new SpinnerNumberModel(0, 0, Integer.MAX_VALUE, 1));

    public FilterDialog() {
        setSize(new Dimension(800, 500));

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
        innerPanel.add(timeTo, "wrap, w 70!, grow");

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
}
