package gusto.controller;

import gusto.view.dialogs.EntityDialog;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Optional;

import static javax.swing.JOptionPane.*;

public abstract class EntityDialogController<E, D extends EntityDialog> {
    protected final D dialog;
    private Optional<E> entity = Optional.empty();

    public EntityDialogController(D dialog) {
        this.dialog = dialog;
    }
    public Optional<E> showDialog(JComponent parentComponent, String title) {

        JButton ok = new JButton("OK");
        JButton cancel = new JButton("Cancel");
        JOptionPane optionPane = new JOptionPane(
                dialog.getMainPanel(),
                PLAIN_MESSAGE,
                YES_NO_OPTION,
                null,
                new Object[]{ok, cancel},
                null
        );

        JDialog optionDialog = optionPane.createDialog(parentComponent, title);
        ok.addActionListener(ea -> {
            if (validate()) {
                entity = Optional.of(getEntity());
                optionDialog.dispose();
            } else {
                JOptionPane.showMessageDialog(dialog.getMainPanel(), "Invalid input");
            }
        });

        cancel.addActionListener(ea -> optionDialog.dispose());

        optionDialog.setVisible(true);
        return entity;
    }


    public abstract E getEntity();
    public abstract boolean validate();
}
