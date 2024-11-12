package gusto.APP.actions;

import gusto.APP.model.tableModels.MainTableModel;
import gusto.APP.utils.Icons;
import gusto.APP.utils.ModelGenerator;
import gusto.APP.view.panels.MainPanel;

import javax.swing.*;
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

//        this.table = table;

        putValue(SHORT_DESCRIPTION, "Add");
        putValue(MNEMONIC_KEY, KeyEvent.VK_A);
        putValue(ACCELERATOR_KEY, KeyStroke.getKeyStroke("ctrl N"));
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        int[] selectedRows = table.getSelectedRows();

        MainTableModel tableModel = (MainTableModel) table.getModel();
        int modelRow = table.convertRowIndexToModel(selectedRows[0]);
        var instance = tableModel.getEntity(modelRow);

        var dialog = tableModel.getDialog(null, instance);
        var updatedInstance = dialog.showDialog(null, "Edit");
        updatedInstance.ifPresent(o -> tableModel.updateRow(selectedRows[0] , o));
        this.mainPanel.updateFooter();
    }
}
