package gusto.app.view.panels;

import gusto.app.actions.AddAction;
import gusto.app.actions.DeleteAction;
import gusto.app.actions.EditAction;
import gusto.app.model.tableModels.UnitTableModel;
import gusto.app.renderers.BaseUnitRenderer;
import gusto.app.renderers.DoubleRenderer;
import gusto.common.enums.BaseUnit;

import javax.swing.*;
import javax.swing.event.ListSelectionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Panel for Units tab
 */
public class UnitPanel extends MainPanel {
    private UnitTableModel unitTableModel;

    public UnitPanel(UnitTableModel model, JFrame frame) {
        super(frame);
        unitTableModel = model;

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
    protected void rowSelectionChanged(ListSelectionEvent e) {
        super.rowSelectionChanged(e);

        // Edit should not be available to Units
        editAction.setEnabled(false);
    }

    @Override
    public void refresh() {
        super.refresh();

        if (unitTableModel != null) {
            unitTableModel.refresh();
        }
    }
}
