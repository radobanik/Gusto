package gusto.view.dialogs;

import gusto.DAL.entity.Category;
import gusto.DAL.entity.Ingredient;
import gusto.DAL.entity.Unit;
import gusto.model.IngredientsTableModel;
import gusto.renderers.CategoryComboBoxRenderer;
import gusto.renderers.UnitComboBoxRenderer;
import net.miginfocom.swing.MigLayout;
import javax.swing.*;
import javax.swing.table.TableModel;
import java.awt.*;
import java.awt.event.ItemListener;

public class RecipeDialog extends EntityDialog {
    private final JPanel panel = new JPanel();
    private final JTextField recipeName = new JTextField();
    private final JComboBox<Category> categoryComboBox = new JComboBox<>();
    private final JPanel colorBox = new JPanel();
    private final JTable ingredientsTable = new JTable();
    private final JTextArea recipeInstructions = new JTextArea();


    public RecipeDialog() {
        setSize(new Dimension(500, 500));

        panel.setLayout(new MigLayout());

        JPanel topPanel = new JPanel(new MigLayout());
        topPanel.add(new JLabel("Name:"));
        topPanel.add(recipeName, "grow, wmin 250lp, wrap");

        topPanel.add(new JLabel("Category:"));
        topPanel.add(categoryComboBox, "grow, wmin 250lp");
        categoryComboBox.setRenderer(new CategoryComboBoxRenderer());
        topPanel.add(colorBox, "grow, w 20!, h 20!, wrap");
        panel.add(topPanel, "wrap");

        panel.add(new JLabel("Ingredients:"), "wrap");

        panel.add(new JScrollPane(ingredientsTable), "grow, wrap, wmin 600lp, h 200!");
        ingredientsTable.setDefaultRenderer(Unit.class, new UnitComboBoxRenderer());

        panel.add(new JLabel("Instructions:"), "wrap");

        panel.add(new JScrollPane(recipeInstructions), "wmin 600lp, h 200!");

        add(panel);
    }

    public void setIngredientsTableModel(IngredientsTableModel ingredientsTableModel) {
        ingredientsTable.setModel(ingredientsTableModel);
        ingredientsTable.setAutoCreateRowSorter(true);
    }

    public String getName() {
        return recipeName.getText();
    }

    public void setName(String name) {
        recipeName.setText(name);
    }

    public void setColor(Color color) {
        colorBox.setBackground(color);
        colorBox.setForeground(color);
    }

    public void setComboBox(ComboBoxModel<Category> categoryModel) {
        categoryComboBox.setModel(categoryModel);
    }

    public void setComboBoxListener(ItemListener listener) {
        categoryComboBox.addItemListener(listener);
    }

    public void setTable(TableModel ingredientTableModel) {
        ingredientsTable.setModel(ingredientTableModel);
    }

    public String getInstructions() {
        return recipeInstructions.getText();
    }

    public void setInstructions(String instructions) {
        recipeInstructions.setText(instructions);
    }
}
