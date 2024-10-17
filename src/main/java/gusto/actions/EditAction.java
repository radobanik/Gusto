package gusto.actions;

import gusto.model.ModelType;
import gusto.utils.Icons;

import javax.swing.AbstractAction;
import javax.swing.JTable;
import javax.swing.KeyStroke;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;

public final class EditAction extends AbstractAction {

//    private final JTable table;

    public EditAction(JTable table, ModelType modelType) {
        super("Add", Icons.EDIT_ICON);

//        this.table = table;

        putValue(SHORT_DESCRIPTION, String.format("Add %s", modelType.toString().toLowerCase()));
        putValue(MNEMONIC_KEY, KeyEvent.VK_A);
        putValue(ACCELERATOR_KEY, KeyStroke.getKeyStroke("ctrl N"));
    }

    @Override
    public void actionPerformed(ActionEvent e) {

    }
}
