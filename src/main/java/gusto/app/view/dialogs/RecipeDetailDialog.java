package gusto.app.view.dialogs;

import gusto.app.model.RecipeIngredientsTableModel;
import gusto.app.renderers.BaseRenderer;
import gusto.app.renderers.UnitRenderer;
import gusto.app.utils.utils;
import gusto.business.models.CategoryModel;
import gusto.business.models.UnitModel;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import javax.swing.table.TableModel;
import java.awt.*;

public class RecipeDetailDialog extends EntityDialog {
    private final JPanel panel = new JPanel();
    private final JLabel recipeName = new JLabel();
    private final JTextArea description = new JTextArea();
    private final JPanel categoryColorPanel = new JPanel();
    private final JLabel categoryName = new JLabel();
    private final JLabel portions = new JLabel();
    private final JLabel timeToPrepare = new JLabel();
    private final JLabel totalKcal = new JLabel();
    private final JTable ingredientsTable = new JTable();
    private final JTextArea recipeInstructions = new JTextArea();

    public RecipeDetailDialog() {
        panel.setLayout(new MigLayout());

        JPanel innerPanel = new JPanel(new MigLayout());
        innerPanel.add(new JLabel("Name:"), "grow");
        innerPanel.add(recipeName, "grow, wrap");

        innerPanel.add(new JLabel("Description:"), "grow, aligny top");
        innerPanel.add(new JScrollPane(description), "grow, wrap, wmin 250lp");
        description.setLineWrap(true);
        description.setWrapStyleWord(true);
        description.setRows(3);
        description.setEditable(false);
        panel.add(innerPanel, "wrap");

        innerPanel.add(new JLabel("Category:"), "grow");
        innerPanel.add(categoryColorPanel, "grow, wmin 250lp");
        categoryColorPanel.add(categoryName);
        categoryColorPanel.setLayout(new FlowLayout(FlowLayout.LEFT));

        innerPanel = new JPanel(new MigLayout());

        innerPanel.add(new JLabel("Portions:"), "grow");
        innerPanel.add(portions, "grow, wrap");

        innerPanel.add(new JLabel("Time to prepare(minutes):"), "grow");
        innerPanel.add(timeToPrepare, "grow, wrap");

        innerPanel.add(new JLabel("Total nutrition value(kcal):"));
        innerPanel.add(totalKcal, "grow, wrap");
        panel.add(innerPanel, "wrap");

        panel.add(new JLabel("Ingredients:"), "wrap");

        panel.add(new JScrollPane(ingredientsTable), "grow, wrap, w 400!, h 150!");
        ingredientsTable.setDefaultRenderer(UnitModel.class, new UnitRenderer(false));
        ingredientsTable.setDefaultRenderer(Double.class, new BaseRenderer<>(Double.class));
        ingredientsTable.setDefaultRenderer(String.class, new BaseRenderer<>(String.class));
        ingredientsTable.setRowSelectionAllowed(false);

        panel.add(new JLabel("Instructions:"), "grow, wrap");
        panel.add(new JScrollPane(recipeInstructions), "w 400lp!, h 150!");
        recipeInstructions.setLineWrap(true);
        recipeInstructions.setWrapStyleWord(true);
        recipeInstructions.setEditable(false);
        add(panel);
    }

    public void setIngredientsTableModel(RecipeIngredientsTableModel ingredientsTableModel) {
        ingredientsTable.setModel(ingredientsTableModel);
        ingredientsTable.setAutoCreateRowSorter(true);
    }

    public void setName(String name) {
        recipeName.setText(name);
    }

    public void setDescription(String name) {
        description.setText(name);
    }

    public void setCategory(CategoryModel category) {
        Color color = utils.hexToColorConvertor(category.color());
        categoryColorPanel.setBackground(color);
        categoryName.setText(category.name());
        categoryName.setForeground(utils.getGoodForegroundColor(color));
    }

    public void setTable(TableModel ingredientTableModel) {
        ingredientsTable.setModel(ingredientTableModel);
    }

    public void setInstructions(String instructions) {
        recipeInstructions.setText(instructions);
    }

    public void setPortions(int portions) {
        this.portions.setText(Integer.toString(portions));
    }

    public void setTimeToPrepare(int timeToPrepare) {
        this.timeToPrepare.setText(Integer.toString(timeToPrepare));
    }

    public void setTotalNutritionValue(double totalKcal) {
        this.totalKcal.setText(Double.toString(totalKcal));
    }
}
