package gusto.view.panels;

import gusto.model.ModelType;
import gusto.model.UnitTableModel;

import javax.swing.*;
import javax.swing.event.ListSelectionEvent;

public class UnitPanel extends MainPanel {
    public UnitPanel() {
        super(ModelType.UNIT);


        var model = new UnitTableModel(modelGenerator.getUnits());
        var table = new JTable(model);
        table.setAutoCreateRowSorter(true);
        table.getSelectionModel().addListSelectionListener(this::rowSelectionChanged);
        this.tableScrollPane = new JScrollPane(table);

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
