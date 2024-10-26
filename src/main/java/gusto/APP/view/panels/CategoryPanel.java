package gusto.APP.view.panels;

import gusto.APP.actions.AddAction;
import gusto.APP.actions.DeleteAction;
import gusto.APP.actions.EditAction;
import gusto.APP.model.tableModels.CategoryTableModel;
import gusto.APP.renderers.CategoryColorRenderer;

import javax.swing.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class CategoryPanel extends MainPanel {
    public CategoryPanel() {
        super();

        var model = new CategoryTableModel(modelGenerator.getCategories());
        var table = new BasePanelTable(model);
        table.getColumnModel().getColumn(1).setCellRenderer(new CategoryColorRenderer());
        table.getSelectionModel().addListSelectionListener(this::rowSelectionChanged);
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                CategoryPanel.this.rowClicked(e, table);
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
