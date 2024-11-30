package gusto.app.actions;

import gusto.app.controller.ExportController;
import gusto.app.utils.Icons;
import gusto.app.view.MainWindow;
import gusto.business.models.RecipeFilterModel;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.Optional;

public class ExportAction extends AbstractAction {
    private final MainWindow mainWindow;

    public ExportAction(MainWindow window) {
        super("Export", Icons.EXPORT_ICON);

        this.mainWindow = window;
        putValue(SHORT_DESCRIPTION, "Export a file");
        putValue(MNEMONIC_KEY, KeyEvent.VK_I);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        var exportController = new ExportController(new RecipeFilterModel(
                new ArrayList<>(),
                null,
                Optional.empty(),
                Optional.empty(),
                Optional.empty(),
                Optional.empty())
        );

        exportController.showDialog(mainWindow.frame, "Export");
    }
}
