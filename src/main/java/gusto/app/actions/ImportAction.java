package gusto.app.actions;

import gusto.AppContext;
import gusto.app.controller.ImportController;
import gusto.app.model.ImportMode;
import gusto.app.model.ImportModel;
import gusto.app.utils.Icons;
import gusto.app.view.MainWindow;
import gusto.app.view.interfaces.Refreshable;
import gusto.business.loaders.RecipeLoader;
import gusto.business.models.RecipeDataModel;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.util.Optional;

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
        Optional<ImportModel> result = importController.showDialog(this.mainWindow.frame, "Import");
        if (result.isEmpty()) {
            return;
        }

        ImportModel importModel = result.get();
        mainWindow.startImportExport();
        var loader = AppContext.getClass(RecipeLoader.class);
        try {
            new SwingWorker<Void, Integer>() {
                private boolean successfulImport = true;
                @Override
                protected Void doInBackground() throws Exception {
                    RecipeDataModel res = loader.importRecipes(importModel.path(), importModel.mode(), false);
                    if (importModel.mode() == ImportMode.ABORT && res == null) {
                        JOptionPane.showMessageDialog(mainWindow.frame, "Import aborted, conflicting entities", "Error", JOptionPane.ERROR_MESSAGE);
                        successfulImport = false;
                    }
                    return null;
                }

                @Override
                protected void done() {
                    if (successfulImport) {
                        JOptionPane.showMessageDialog(mainWindow.frame, "Import completed!", "Info", JOptionPane.INFORMATION_MESSAGE);
                    }

                    mainWindow.finishImportExport();
                    for (Component p : mainWindow.panels) {
                        if (p instanceof Refreshable) {
                            ((Refreshable) p).refresh();
                        }
                    }
                }
            }.execute();
        } catch (Exception exception) {
            JOptionPane.showMessageDialog(mainWindow.frame, exception.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            mainWindow.finishImportExport();
        }
    }
}
