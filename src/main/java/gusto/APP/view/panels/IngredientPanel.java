package gusto.APP.view.panels;

import gusto.APP.actions.AddAction;
import gusto.APP.actions.DeleteAction;
import gusto.APP.actions.EditAction;
import gusto.APP.model.tableModels.IngredientTableModel;
import gusto.APP.renderers.BaseRenderer;
import gusto.APP.renderers.IngredientNutritionValueRenderer;
import gusto.APP.renderers.IngredientRenderer;
import gusto.BL.models.IngredientModel;

import javax.swing.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Panel for Ingredients tab
 */
public class IngredientPanel extends MainPanel {
    public IngredientPanel(IngredientTableModel model) {
        super();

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

        this.addAction = new AddAction(this, model);
        toolBar.add(this.addAction);
        this.editAction = new EditAction(table);
        this.editAction.setEnabled(false);
        toolBar.add(this.editAction);
        this.deleteAction = new DeleteAction(this, table);
        this.deleteAction.setEnabled(false);
        toolBar.add(deleteAction);

        table.setComponentPopupMenu(popupMenu);

        SpringLayout sl = (SpringLayout) this.getLayout();
        organizeUI(sl);
    }

}
