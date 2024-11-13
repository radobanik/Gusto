package gusto.APP.actions;

import gusto.APP.controller.ImportController;
import gusto.APP.utils.Icons;
import gusto.APP.view.MainWindow;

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
        importController.showDialog(null, "Import");
        mainWindow.refresh();

    }
}
