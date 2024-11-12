package gusto.APP.view.dialogs;

import gusto.APP.controller.ActionContainer;
import gusto.APP.model.ComboBoxModelAdapter;
import gusto.APP.model.RecipeIngredientsTableModel;
import gusto.APP.renderers.BaseRenderer;
import gusto.APP.renderers.CategoryRenderer;
import gusto.APP.renderers.UnitRenderer;
import gusto.APP.utils.Icons;
import gusto.APP.utils.ModelGenerator;
import gusto.APP.utils.utils;
import gusto.BL.models.CategoryModel;
import gusto.BL.models.UnitModel;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.TableModel;
import java.awt.*;
import java.awt.event.InputEvent;
import java.awt.event.ItemListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Collection;

public class RecipeDialog extends EntityDialog {
    private final JPanel panel = new JPanel();
    private final JTextField recipeName = new JTextField();
    private final JTextArea description = new JTextArea();
    private final JComboBox<CategoryModel> categoryComboBox = new JComboBox<>();
    private final JSpinner portions = new JSpinner(new SpinnerNumberModel(0, 0, Integer.MAX_VALUE, 1));
    private final JSpinner timeToPrepare = new JSpinner(new SpinnerNumberModel(0, 0, Integer.MAX_VALUE, 1));
    private final JTable ingredientsTable = new JTable();
    private int lastSelectedRowIndex = -1;
    private final JTextArea recipeInstructions = new JTextArea();

    private final ActionContainer add = new ActionContainer("Add", Icons.ADD_ICON);
    private final ActionContainer edit = new ActionContainer("Edit", Icons.EDIT_ICON);
    private final ActionContainer delete = new ActionContainer("Delete", Icons.DELETE_ICON);
    private final JCheckBox calculateToBaseUnits = new JCheckBox("Calculate to base units");


    public RecipeDialog() {
        panel.setLayout(new MigLayout());

        JPanel innerPanel = new JPanel(new MigLayout());
        innerPanel.add(new JLabel("Name: *"), "grow");
        innerPanel.add(recipeName, "grow, wmin 250lp, wrap");

        innerPanel.add(new JLabel("Description:"), "grow, aligny top");
        JScrollPane scrollPane = new JScrollPane(description);
        description.setLineWrap(true);
        description.setWrapStyleWord(true);
        innerPanel.add(scrollPane, "grow, wrap, wmin 250lp");
        description.setRows(3);
        panel.add(innerPanel, "wrap");

        innerPanel.add(new JLabel("Category: *"), "grow");
        innerPanel.add(categoryComboBox, "grow, wmin 250lp");
        categoryComboBox.setRenderer(new CategoryRenderer());

        innerPanel = new JPanel(new MigLayout());

        innerPanel.add(new JLabel("Portions: *"), "grow");
        innerPanel.add(portions, "wmin 50lp, wrap");

        innerPanel.add(new JLabel("Time to prepare(minutes): *"), "grow");
        innerPanel.add(timeToPrepare, "wmin 50lp, wrap");

        panel.add(innerPanel, "wrap");

        panel.add(new JLabel("Ingredients:"), "wrap");

        JToolBar toolBar = new JToolBar();
        toolBar.setFloatable(false);
        toolBar.setBackground(null);
        toolBar.add(add);
        toolBar.add(edit);
        edit.setEnabled(false);
        toolBar.add(delete);
        delete.setEnabled(false);
        toolBar.add(calculateToBaseUnits);
        panel.add(toolBar, "wrap, grow, w 400!");

        scrollPane = new JScrollPane(ingredientsTable);
        scrollPane.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int clickedRow = ingredientsTable.rowAtPoint(e.getPoint());
                System.out.println(String.format("scroll pane clicked row: %d", clickedRow));
                if (clickedRow == -1 || clickedRow >= ingredientsTable.getRowCount()) {
                    ingredientsTable.clearSelection();
                }
            }
        });

        panel.add(scrollPane, "grow, wrap, w 400!, h 150!");
        ingredientsTable.setDefaultRenderer(UnitModel.class, new UnitRenderer());
        ingredientsTable.setDefaultRenderer(Double.class, new BaseRenderer<>(Double.class));
        ingredientsTable.setDefaultRenderer(String.class, new BaseRenderer<>(String.class));
        ingredientsTable.setDefaultEditor(Double.class, new DefaultCellEditor(new JTextField()));

        panel.add(new JLabel("Instructions:"), "grow, wrap");

        panel.add(new JScrollPane(recipeInstructions), "w 400lp!, h 150!");
        recipeInstructions.setLineWrap(true);
        recipeInstructions.setWrapStyleWord(true);

        add(panel);
    }

    public void setUnitInlineEditor(ListModel<UnitModel> unitListModel) {
        var editorComboBox = new JComboBox<UnitModel>(new ComboBoxModelAdapter<>(unitListModel));
        editorComboBox.setRenderer(new UnitRenderer());
        ingredientsTable.setDefaultEditor(UnitModel.class, new DefaultCellEditor(editorComboBox));
    }

    public void setIngredientsTableModel(RecipeIngredientsTableModel ingredientsTableModel) {
        ingredientsTable.setModel(ingredientsTableModel);
        ingredientsTable.setAutoCreateRowSorter(true);
        ingredientsTable.getSelectionModel().addListSelectionListener(this::rowSelectionChanged);
        ingredientsTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                // When is CTRL selection or more rows are selected, continue with default behaviour
                int clickedRow = ingredientsTable.rowAtPoint(e.getPoint());
                System.out.println(String.format("clicked row: %d", clickedRow));
                System.out.println(String.format("last selected row: %d", lastSelectedRowIndex));
                boolean isCtrlOrShift = (e.getModifiersEx() & (InputEvent.CTRL_DOWN_MASK | InputEvent.SHIFT_DOWN_MASK)) != 0;
                if (isCtrlOrShift || ingredientsTable.getSelectedRows().length != 1) {
                    if (ingredientsTable.getSelectedRows().length == 1) {
                        lastSelectedRowIndex = ingredientsTable.getSelectedRow();
                    } else {
                        lastSelectedRowIndex = -1;
                    }
                    return;
                }

                if (clickedRow == lastSelectedRowIndex) {
                    ingredientsTable.clearSelection();
                    lastSelectedRowIndex = -1;
                } else {
                    lastSelectedRowIndex = clickedRow;
                }

            }
        });
    }

    public String getName() {
        return recipeName.getText();
    }

    public void setName(String name) {
        recipeName.setText(name);
    }

    public String getDescription() {
        return description.getText();
    }

    public void setDescription(String name) {
        description.setText(name);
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
    public int getPortions() {
        return (Integer) portions.getModel().getValue();
    }

    public int getTimeToPrepare() {
        return (Integer) timeToPrepare.getModel().getValue();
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
    public boolean calculateToBaseUnits() {
        return calculateToBaseUnits.isSelected();
    }
    public void setCalculateToBaseUnitsAction(Action action) {
        calculateToBaseUnits.setAction(action);
    }

    public JTable getIngredientsTable() {
        return ingredientsTable;
    }

    private void rowSelectionChanged(ListSelectionEvent e) {
        var selectionModel = (DefaultListSelectionModel) e.getSource();

        edit.setEnabled(selectionModel.getSelectedItemsCount() == 1);
        delete.setEnabled(selectionModel.getSelectedItemsCount() >= 1);
    }
}
