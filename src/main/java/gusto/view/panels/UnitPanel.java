package gusto.view.panels;

import gusto.actions.AddAction;
import gusto.actions.DeleteAction;
import gusto.actions.EditAction;
import gusto.model.ModelType;
import gusto.model.tableModels.UnitTableModel;

import javax.swing.*;
import javax.swing.event.ListSelectionEvent;

public class UnitPanel extends MainPanel {
    public UnitPanel() {
        super();


        var model = new UnitTableModel(modelGenerator.getUnits());
        var table = new JTable(model);
        table.setAutoCreateRowSorter(true);
        table.getSelectionModel().addListSelectionListener(this::rowSelectionChanged);
        this.tableScrollPane = new JScrollPane(table);

        this.addAction = new AddAction(table);
        toolBar.add(this.addAction);
        this.editAction = new EditAction(table);
        this.editAction.setEnabled(false);
        toolBar.add(this.editAction);
        this.deleteAction = new DeleteAction(table);
        this.deleteAction.setEnabled(false);
        toolBar.add(deleteAction);

        table.setComponentPopupMenu(popupMenu);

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
