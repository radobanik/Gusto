package gusto.app.actions;

import gusto.app.model.tableModels.MainTableModel;
import gusto.app.utils.Icons;
import gusto.app.view.interfaces.Refreshable;
import gusto.app.view.panels.MainPanel;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;

/**
 * Action for editing existing entries in Table
 */
public final class EditAction extends AbstractAction {

    private final JTable table;
    private final MainPanel mainPanel;

    public EditAction(JTable table, MainPanel mainPanel) {
        super("Edit", Icons.EDIT_ICON);
        this.table = table;
        this.mainPanel = mainPanel;

        putValue(SHORT_DESCRIPTION, "Add");
        putValue(MNEMONIC_KEY, KeyEvent.VK_A);
        putValue(ACCELERATOR_KEY, KeyStroke.getKeyStroke("ctrl E"));
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        int[] selectedRows = table.getSelectedRows();

        MainTableModel tableModel = (MainTableModel) table.getModel();
        int modelRow = table.convertRowIndexToModel(selectedRows[0]);
        var instance = tableModel.getEntity(modelRow);

        var dialog = tableModel.getDialog(instance, mainPanel.isBlockedUpdate());
        var updatedInstance = dialog.showDialog(this.mainPanel.frame, "Edit");

        if (updatedInstance.isPresent()) {
            for (Component p : this.mainPanel.getParent().getComponents()) {
                if (p instanceof Refreshable) {
                    ((Refreshable) p).refresh();
                }
            }
        }

        this.mainPanel.notifyEdit();
    }
}
