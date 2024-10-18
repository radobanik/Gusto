package gusto.controller;

import gusto.view.dialogs.EntityDialog;

import javax.swing.*;
import java.util.Optional;

import static javax.swing.JOptionPane.*;

public abstract class EntityDialogController<E, D extends EntityDialog> {
    protected final D dialog;

    public EntityDialogController(D dialog) {
        this.dialog = dialog;
    }
    public Optional<E> showDialog(JComponent parentComponent, String title) {
        int result = JOptionPane.showOptionDialog(parentComponent, dialog.getMainPanel(), title,
                OK_CANCEL_OPTION, PLAIN_MESSAGE, null, null, null);
        if (result == OK_OPTION) {
            return Optional.of(getEntity());
        } else {
            return Optional.empty();
        }
    }

    public abstract E getEntity();
}
