package gusto.APP.view.panels;

import gusto.APP.actions.AddAction;
import gusto.APP.actions.DeleteAction;
import gusto.APP.actions.EditAction;
import gusto.APP.model.tableModels.UnitTableModel;
import gusto.APP.renderers.BaseUnitRenderer;
import gusto.APP.renderers.DoubleRenderer;
import gusto.BL.facades.factories.interfaces.FacadeFactory;
import gusto.COMMON.enums.BaseUnit;

import javax.swing.*;
import javax.swing.event.ListSelectionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Panel for Units tab
 */
public class UnitPanel extends MainPanel {
    public UnitPanel(UnitTableModel model, JFrame frame, FacadeFactory facade) {
        super(frame, facade);

        var table = new BasePanelTable(model);
        table.getSelectionModel().addListSelectionListener(this::rowSelectionChanged);
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                UnitPanel.this.rowClicked(e, table);
            }
        });
        table.setDefaultRenderer(Double.class, new DoubleRenderer());
        table.setDefaultRenderer(BaseUnit.class, new BaseUnitRenderer(true));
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

    @Override
    protected void rowSelectionChanged(ListSelectionEvent e) {
        super.rowSelectionChanged(e);

        // Edit should not be available to Units
        editAction.setEnabled(false);
    }
}
