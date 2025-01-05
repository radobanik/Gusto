package gusto.app.controller;

import gusto.app.view.dialogs.EntityDialog;

import javax.swing.*;
import java.awt.*;
import java.util.Optional;

public abstract class ModelDialogController<E, D extends EntityDialog> {
    protected final D dialog;
    private final JPanel dialogButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
    protected JFrame parentFrame;
    private Optional<E> modelToReturn = Optional.empty();
    protected JButton ok = new JButton("OK");

    public ModelDialogController(D dialog) {
        this.dialog = dialog;
    }

    public Optional<E> showDialog(JFrame parentFrame, String title) {
        this.parentFrame = parentFrame;

        JButton cancel = new JButton("Cancel");
        addButton(ok);
        addButton(cancel);

        JDialog dialogContainer = new JDialog(parentFrame);
        dialogContainer.requestFocus();
        dialogContainer.setLayout(new BorderLayout());
        dialogContainer.setTitle(title);

        dialogContainer.add(dialog.getMainPanel(), BorderLayout.NORTH);
        dialogContainer.add(dialogButtons, BorderLayout.SOUTH);

        ok.addActionListener(ea -> {
            if (validateAndSave()) {
                modelToReturn = Optional.of(getEntity());
                dialogContainer.dispose();
            }
        });

        cancel.addActionListener(ea -> dialogContainer.dispose());
        dialogContainer.pack();

        dialogContainer.setLocationRelativeTo(parentFrame);
        dialogContainer.setResizable(false);
        dialogContainer.setModal(true);
        dialogContainer.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowOpened(java.awt.event.WindowEvent e) {
                SwingUtilities.invokeLater(dialogContainer::requestFocusInWindow);
            }
        });

        dialogContainer.setVisible(true);
        return modelToReturn;
    }


    protected abstract E getEntity();

    protected void showWarning(String warning) {
        JOptionPane.showMessageDialog(this.parentFrame, warning, "Warning", JOptionPane.WARNING_MESSAGE);
    }

    protected void showError(String error) {
        JOptionPane.showMessageDialog(this.parentFrame, error, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public abstract boolean validateAndSave();

    public void addButton(JButton button) {
        dialogButtons.add(button, dialogButtons.getComponentCount());
    }
}
