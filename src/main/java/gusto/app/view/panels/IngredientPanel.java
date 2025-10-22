package gusto.app.view.panels;

import gusto.app.actions.AddAction;
import gusto.app.actions.DeleteAction;
import gusto.app.actions.EditAction;
import gusto.app.model.tableModels.IngredientTableModel;
import gusto.app.renderers.IngredientNutritionValueRenderer;

import javax.swing.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Panel for Ingredients tab
 */
public class IngredientPanel extends MainPanel {
    private IngredientTableModel ingredientTableModel;

    public IngredientPanel(IngredientTableModel model, JFrame frame) {
        super(frame);
        ingredientTableModel = model;

        var table = new BasePanelTable(model);
        table.getSelectionModel().addListSelectionListener(this::rowSelectionChanged);
        table.addMouseListener(new MouseAdapter() {

            @Override
            public void mouseClicked(MouseEvent e) {
                IngredientPanel.this.rowClicked(e, table);
            }
        });
        table.setDefaultRenderer(Integer.class, new IngredientNutritionValueRenderer<>(Integer.class));
        this.tableScrollPane = new JScrollPane(table);
        setTableUnselect(table);

        this.addAction = new AddAction(this, model, frame);
        toolBar.add(this.addAction);
        this.editAction = new EditAction(table, this);
        this.editAction.setEnabled(false);
        toolBar.add(this.editAction);
        this.deleteAction = new DeleteAction(this, table);
        this.deleteAction.setEnabled(false);
        toolBar.add(deleteAction);

        table.setComponentPopupMenu(popupMenu);

        table.setAutoCreateRowSorter(true);
        table.getRowSorter().toggleSortOrder(0);

        SpringLayout sl = (SpringLayout) this.getLayout();
        organizeUI(sl);
    }

    @Override
    public void refresh() {
        super.refresh();

        if (ingredientTableModel != null) {
            ingredientTableModel.refresh();
        }
    }
}
