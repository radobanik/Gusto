package gusto.app.actions;

import gusto.app.controller.ImportController;
import gusto.app.utils.Icons;
import gusto.app.view.MainWindow;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;

public class ImportAction extends AbstractAction {
    private final MainWindow mainWindow;

    public ImportAction(MainWindow window) {
        super("Import", Icons.IMPORT_ICON);
        this.mainWindow = window;
        putValue(SHORT_DESCRIPTION, "Import data from a file");
        putValue(MNEMONIC_KEY, KeyEvent.VK_E);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        var importController = new ImportController();
        importController.showDialog(this.mainWindow.frame, "Import");
        mainWindow.refresh();
    }
}
