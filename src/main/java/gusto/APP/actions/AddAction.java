package gusto.APP.actions;

import gusto.APP.model.tableModels.MainTableModel;
import gusto.APP.utils.Icons;
import gusto.APP.utils.ModelGenerator;
import gusto.APP.view.panels.MainPanel;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;

public final class AddAction extends AbstractAction {

    private final MainPanel panel;
    private final JTable table;
    private MainTableModel tableModel;


    public AddAction(MainPanel panel, JTable table) {
        super("Add", Icons.ADD_ICON);
        this.panel = panel;
        this.table = table;

//        this.table = table;

        putValue(SHORT_DESCRIPTION, "Add");
        putValue(MNEMONIC_KEY, KeyEvent.VK_A);
        putValue(ACCELERATOR_KEY, KeyStroke.getKeyStroke("ctrl N"));
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        this.tableModel = (MainTableModel) table.getModel();
        var dialog = tableModel.getDialog(new ModelGenerator(), null);
        dialog.showDialog(null, "Add");
        this.panel.UpdateFooter();
    }
}
