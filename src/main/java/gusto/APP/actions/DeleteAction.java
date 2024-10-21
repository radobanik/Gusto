package gusto.APP.actions;

import gusto.APP.utils.Icons;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;

public final class DeleteAction extends AbstractAction {

    private final JTable table;

    public DeleteAction(JTable table) {
        super("Delete", Icons.DELETE_ICON);
        this.table = table;
        putValue(SHORT_DESCRIPTION, "Delete");
        putValue(MNEMONIC_KEY, KeyEvent.VK_A);
        putValue(ACCELERATOR_KEY, KeyStroke.getKeyStroke("ctrl N"));
    }

    @Override
    public void actionPerformed(ActionEvent e) {

    }
}
