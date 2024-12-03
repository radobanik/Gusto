package gusto.app.view.dialogs;

import gusto.app.model.BoundedList;
import gusto.app.model.ListHover;
import gusto.app.renderers.CategoryRenderer;
import gusto.app.renderers.IngredientRenderer;
import gusto.business.models.CategoryModel;
import gusto.business.models.IngredientModel;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import javax.swing.event.ListSelectionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class FilterDialog extends EntityDialog {
    private final JPanel panel = new JPanel(new MigLayout());
    private final JList availableIngredients = new BoundedList();
    private final JPanel selectedIngredients = new JPanel(new MigLayout("wrap 1, , gapy 0, insets 0"));
    private final JComboBox<CategoryModel> categories = new JComboBox<>();
    private final JTextField portionsFrom = new JTextField();
    private final JTextField portionsTo = new JTextField();
    private final JTextField timeFrom = new JTextField();
    private final JTextField timeTo = new JTextField();

    public FilterDialog() {
        JPanel innerPanel = new JPanel(new MigLayout());
        innerPanel.add(new JLabel("Ingredients:"), "grow, wrap");
        JScrollPane scrollPane = new JScrollPane(availableIngredients);
        availableIngredients.setLayout(new BoxLayout(availableIngredients, BoxLayout.Y_AXIS));
        ListHover hover = new ListHover();
        availableIngredients.setCellRenderer(new IngredientRenderer(hover));
        availableIngredients.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        availableIngredients.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                availableIngredients.repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hover.setHoverIndex(-1);
                availableIngredients.repaint();
            }
        });


        availableIngredients.addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int index = availableIngredients.locationToIndex(e.getPoint());
                hover.setHoverIndex(index);
                availableIngredients.repaint();
            }
        });
        innerPanel.add(scrollPane, "grow, w 150!, h 200!, wrap");
        innerPanel.add(new JSeparator(SwingConstants.VERTICAL), "grow, wrap, w 150!");
        innerPanel.add(new JLabel("Selected ingredients:"), "grow, wrap");
        scrollPane = new JScrollPane(selectedIngredients);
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

    public void setAvailableIngredients(ListModel<IngredientModel> ingredientListModel) {
        availableIngredients.setModel(ingredientListModel);
    }

    public IngredientModel getSelectedAvailableIngredient() {
        return (IngredientModel) availableIngredients.getSelectedValue();
    }

    public void setAvailableIngredientsSelectionListener(ListSelectionListener listener) {
        availableIngredients.addListSelectionListener(listener);
    }

    public JPanel getSelectedItemsPanel() {
        return selectedIngredients;
    }

    public void clearSelectedIngredients() {
        selectedIngredients.removeAll();
        selectedIngredients.repaint();
    }

    public String getPortionsFrom() {
        return portionsFrom.getText();
    }

    public void setPortionsFrom(String from) {
        portionsFrom.setText(from);
    }

    public String getPortionsTo() {
        return portionsTo.getText();
    }

    public void setPortionsTo(String to) {
        portionsTo.setText(to);
    }

    public String getPreparationTimeFrom() {
        return timeFrom.getText();
    }

    public void setPreparationTimeFrom(String from) {
        timeFrom.setText(from);
    }

    public String getPreparationTimeTo() {
        return timeTo.getText();
    }

    public void setPreparationTimeTo(String to) {
        timeTo.setText(to);
    }
}
