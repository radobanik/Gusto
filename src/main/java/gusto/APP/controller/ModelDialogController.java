package gusto.APP.controller;

import gusto.APP.view.dialogs.EntityDialog;

import javax.swing.*;
import java.awt.*;
import java.util.Optional;

public abstract class ModelDialogController<E, D extends EntityDialog> {
    protected final D dialog;
    private Optional<E> modelToReturn = Optional.empty();
    private final JPanel dialogButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT));

    public ModelDialogController(D dialog) {
        this.dialog = dialog;
    }

    public Optional<E> showDialog(JFrame parentFrame, String title) {


        JButton ok = new JButton("OK");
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
            } else {
                JOptionPane.showMessageDialog(dialog.getMainPanel(), "Invalid input");
            }
        });

        cancel.addActionListener(ea -> dialogContainer.dispose());
        dialogContainer.pack();

//        var position = new Point(parentFrame.getX() + parentFrame.getWidth() / 2 - dialogContainer.getWidth() / 2, parentFrame.getY());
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
        JOptionPane.showMessageDialog(null, warning, "Warning", JOptionPane.WARNING_MESSAGE);
    }
    public abstract boolean validateAndSave();

    public void addButton(JButton button) {
        dialogButtons.add(button, dialogButtons.getComponentCount());
    }
}
