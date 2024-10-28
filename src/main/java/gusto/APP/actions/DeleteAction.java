package gusto.APP.actions;

import gusto.APP.utils.Icons;
import gusto.APP.view.panels.MainPanel;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;

/**
 * Action for deleting entry in Table
 */
public final class DeleteAction extends AbstractAction {

    private final MainPanel panel;
    private final JTable table;

    public DeleteAction(MainPanel panel, JTable table) {
        super("Delete", Icons.DELETE_ICON);
        this.panel = panel;
        this.table = table;


        putValue(SHORT_DESCRIPTION, "Delete");
        putValue(MNEMONIC_KEY, KeyEvent.VK_A);
        putValue(ACCELERATOR_KEY, KeyStroke.getKeyStroke("ctrl N"));
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        // Delete entry
        this.panel.updateFooter();
    }
}
