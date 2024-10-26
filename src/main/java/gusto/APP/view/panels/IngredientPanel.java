package gusto.APP.view.panels;

import gusto.APP.actions.AddAction;
import gusto.APP.actions.DeleteAction;
import gusto.APP.actions.EditAction;
import gusto.APP.model.tableModels.IngredientTableModel;
import gusto.APP.renderers.BaseRenderer;

import javax.swing.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class IngredientPanel extends MainPanel {
    public IngredientPanel() {
        super();

        var model = new IngredientTableModel(modelGenerator.getIngredients());
        var table = new BasePanelTable(model);
        table.getSelectionModel().addListSelectionListener(this::rowSelectionChanged);
        table.addMouseListener(new MouseAdapter() {

            @Override
            public void mouseClicked(MouseEvent e) {
                IngredientPanel.this.rowClicked(e, table);
            }
        });
        this.tableScrollPane = new JScrollPane(table);

        this.addAction = new AddAction(this, table);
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
