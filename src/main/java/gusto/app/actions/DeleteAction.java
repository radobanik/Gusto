package gusto.app.actions;

import gusto.app.model.tableModels.MainTableModel;
import gusto.app.utils.Icons;
import gusto.app.view.interfaces.Refreshable;
import gusto.app.view.panels.MainPanel;

import javax.swing.*;
import java.awt.*;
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
        putValue(ACCELERATOR_KEY, KeyStroke.getKeyStroke("ctrl D"));
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        var instances = Arrays.stream(table.getSelectedRows()).map(table::convertRowIndexToModel).mapToObj(tableModel::getEntity).toList();
        tableModel.deleteRows(instances, this.panel.frame);
        for (Component p : this.panel.getParent().getComponents()) {
            if (p instanceof Refreshable) {
                ((Refreshable) p).refresh();
            }
        }
        table.changeSelection(-1, -1, false, false);
        panel.lastSelectedIndex = -1;
    }
}
