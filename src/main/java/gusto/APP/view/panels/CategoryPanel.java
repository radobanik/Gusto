package gusto.APP.view.panels;

import gusto.APP.actions.AddAction;
import gusto.APP.actions.DeleteAction;
import gusto.APP.actions.EditAction;
import gusto.APP.model.tableModels.CategoryTableModel;
import gusto.APP.renderers.CategoryColorRenderer;
import gusto.BL.facades.factories.interfaces.FacadeFactory;

import javax.swing.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Panel for Category tab
 */
public class CategoryPanel extends MainPanel {
    public CategoryPanel(CategoryTableModel model, JFrame frame, FacadeFactory facade) {
        super(frame, facade);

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
}
