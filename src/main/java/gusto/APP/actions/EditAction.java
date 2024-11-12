package gusto.APP.actions;

import gusto.APP.model.tableModels.MainTableModel;
import gusto.APP.utils.Icons;
import gusto.APP.utils.ModelGenerator;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;

/**
 * Action for editing existing entries in Table
 */
public final class EditAction extends AbstractAction {

    private final JTable table;

    public EditAction(JTable table) {
        super("Edit", Icons.EDIT_ICON);
        this.table = table;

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

        var dialog = tableModel.getDialog(new ModelGenerator(), instance);
        var updatedInstance = dialog.showDialog(null, "Edit");
        updatedInstance.ifPresent(o -> tableModel.updateRow(selectedRows[0] - 1, o));  // Rows indexed 1-n
    }
}
