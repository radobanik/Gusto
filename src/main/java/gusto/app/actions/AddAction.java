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

        putValue(SHORT_DESCRIPTION, "Add");
        putValue(MNEMONIC_KEY, KeyEvent.VK_A);
        putValue(ACCELERATOR_KEY, KeyStroke.getKeyStroke("ctrl N"));
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        var dialogController = tableModel.getDialog(null, false);
        var instance = dialogController.showDialog(frame, "Add");
        instance.ifPresent(tableModel::addRow);

        if (instance.isPresent()) {
            for (Component p : this.panel.getParent().getComponents()) {
                if (p instanceof Refreshable) {
                    ((Refreshable) p).refresh();
                }
            }
        }

        panel.lastSelectedIndex = -1;
    }
}
