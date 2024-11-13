package gusto.APP.actions;

import gusto.APP.model.tableModels.MainTableModel;
import gusto.APP.utils.Icons;
import gusto.APP.view.panels.MainPanel;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.util.Arrays;

/**
 * Action for deleting entry in Table
 */
public final class DeleteAction extends AbstractAction {

    private final MainPanel panel;
    private final JTable table;
    private final MainTableModel tableModel;

    public DeleteAction(MainPanel panel, JTable table) {
        super("Delete", Icons.DELETE_ICON);
        this.panel = panel;
        this.table = table;
        this.tableModel = (MainTableModel) table.getModel();


        putValue(SHORT_DESCRIPTION, "Delete");
        putValue(MNEMONIC_KEY, KeyEvent.VK_A);
        putValue(ACCELERATOR_KEY, KeyStroke.getKeyStroke("ctrl N"));
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        var instances = Arrays.stream(table.getSelectedRows()).map(table::convertRowIndexToModel).mapToObj(tableModel::getEntity).toList();
        tableModel.deleteRow(instances);
        // Delete entry
        this.panel.updateFooter();
    }
}
