package gusto.APP.view.dialogs;

import gusto.APP.controller.ActionContainer;
import gusto.APP.model.ComboBoxModelAdapter;
import gusto.APP.model.RecipeIngredientsTableModel;
import gusto.APP.renderers.BaseRenderer;
import gusto.APP.renderers.CategoryRenderer;
import gusto.APP.renderers.UnitRenderer;
import gusto.APP.utils.ModelGenerator;
import gusto.APP.utils.utils;
import gusto.BL.models.CategoryModel;
import gusto.BL.models.UnitModel;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.TableModel;
import java.awt.*;
import java.awt.event.ItemListener;

public class RecipeDialog extends EntityDialog {
    private final JPanel panel = new JPanel();
    private final JTextField recipeName = new JTextField();
    private final JComboBox<CategoryModel> categoryComboBox = new JComboBox<>();
    private final JSpinner portions = new JSpinner(new SpinnerNumberModel(0, 0, Integer.MAX_VALUE, 1));
    private final JSpinner timeToPrepare = new JSpinner(new SpinnerNumberModel(0, 0, Integer.MAX_VALUE, 1));
    private final JTable ingredientsTable = new JTable();
    private final JTextArea recipeInstructions = new JTextArea();

    private final ActionContainer add = new ActionContainer("Add");
    private final ActionContainer edit = new ActionContainer("Edit");
    private final ActionContainer delete = new ActionContainer("Delete");


    public RecipeDialog() {
        panel.setLayout(new MigLayout());

        JPanel innerPanel = new JPanel(new MigLayout());
        innerPanel.add(new JLabel("Name:"), "grow");
        innerPanel.add(recipeName, "grow, wmin 250lp, wrap");

        innerPanel.add(new JLabel("Category:"), "grow");
        innerPanel.add(categoryComboBox, "grow, wmin 250lp");
        categoryComboBox.setRenderer(new CategoryRenderer());
        panel.add(innerPanel, "wrap");

        innerPanel = new JPanel(new MigLayout());

        innerPanel.add(new JLabel("Portions:"), "grow");
        innerPanel.add(portions, "wmin 50lp, wrap");

        innerPanel.add(new JLabel("Time to prepare(minutes):"), "grow");
        innerPanel.add(timeToPrepare, "wmin 50lp, wrap");

        panel.add(innerPanel, "wrap");

        panel.add(new JLabel("Ingredients:"), "wrap");

        JToolBar toolBar = new JToolBar();
        toolBar.setFloatable(false);
        toolBar.setBackground(null);
        toolBar.add(add);
        toolBar.add(edit);
        toolBar.add(delete);
        panel.add(toolBar, "wrap, grow, w 400!");

        panel.add(new JScrollPane(ingredientsTable), "grow, wrap, w 400!, h 150!");
        ingredientsTable.setDefaultRenderer(UnitModel.class, new UnitRenderer());
        ingredientsTable.setDefaultRenderer(Double.class, new BaseRenderer<>(Double.class));
        ingredientsTable.setDefaultRenderer(String.class, new BaseRenderer<>(String.class));
        setInlineEditors();

        panel.add(new JLabel("Instructions:"), "grow, wrap");

        panel.add(new JScrollPane(recipeInstructions), "w 400lp!, h 150!");

        add(panel);
    }

    private void setInlineEditors() {
        ingredientsTable.setDefaultEditor(Double.class, new DefaultCellEditor(new JTextField()));
        var unitsListModel = new DefaultListModel<UnitModel>();
        unitsListModel.addAll(new ModelGenerator().getUnits());
        var editorComboBox = new JComboBox<UnitModel>(new ComboBoxModelAdapter<>(unitsListModel));
        editorComboBox.setRenderer(new UnitRenderer());
        var editor = new DefaultCellEditor(editorComboBox);
        ingredientsTable.setDefaultEditor(UnitModel.class, new DefaultCellEditor(editorComboBox));
    }

    public void setIngredientsTableModel(RecipeIngredientsTableModel ingredientsTableModel) {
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
        categoryComboBox.setBackground(color);
        categoryComboBox.setForeground(utils.getGoodForegroundColor(color));
    }

    public void setComboBox(ComboBoxModel<CategoryModel> categoryModel) {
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

    public void setPortions(int portions) {
        this.portions.getModel().setValue(portions);
    }

    public void setTimeToPrepare(int time) {
        timeToPrepare.getModel().setValue(time);
    }

    public void setAddAction(Action action) {
        add.setAction(action);
    }

    public void setEditAction(Action action) {
        edit.setAction(action);
    }

    public void setDeleteAction(Action action) {
        delete.setAction(action);
    }

    public void setTableSelectionListener(ListSelectionListener listener) {
        ingredientsTable.getSelectionModel().addListSelectionListener(listener);
    }

    public JTable getIngredientsTable() {
        return ingredientsTable;
    }
}
