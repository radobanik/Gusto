package gusto.APP.actions;

import gusto.APP.model.tableModels.MainTableModel;
import gusto.APP.utils.Icons;
import gusto.APP.utils.ModelGenerator;
import gusto.APP.view.panels.MainPanel;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;

/**
 * Action for adding a new entry inside Table
 */
public final class AddAction extends AbstractAction {

    private final MainPanel panel;
    private final MainTableModel tableModel;
    private final JFrame frame;


    public AddAction(MainPanel panel, MainTableModel tableModel, JFrame frame) {
        super("Add", Icons.ADD_ICON);
        this.panel = panel;
        this.tableModel = tableModel;
        this.frame = frame;

//        this.table = table;

        putValue(SHORT_DESCRIPTION, "Add");
        putValue(MNEMONIC_KEY, KeyEvent.VK_A);
        putValue(ACCELERATOR_KEY, KeyStroke.getKeyStroke("ctrl N"));
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        var dialog = tableModel.getDialog(new ModelGenerator(), null);
        var instance = dialog.showDialog(frame, "Add");
        instance.ifPresent(tableModel::addRow);
        this.panel.updateFooter();
    }
}
