package gusto.app.actions;

import gusto.AppContext;
import gusto.app.controller.ExportController;
import gusto.app.model.ExportModel;
import gusto.app.model.tableModels.RecipeTableModel;
import gusto.app.utils.Icons;
import gusto.app.view.MainWindow;
import gusto.business.loaders.RecipeLoader;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.util.Optional;

public class ExportAction extends AbstractAction {
    private final RecipeTableModel tableModel;
    private final MainWindow mainWindow;

    public ExportAction(MainWindow window, RecipeTableModel tableModel) {
        super("Export", Icons.EXPORT_ICON);

        this.mainWindow = window;
        this.tableModel = tableModel;
        putValue(SHORT_DESCRIPTION, "Export a file");
        putValue(MNEMONIC_KEY, KeyEvent.VK_I);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        var exportController = new ExportController(tableModel.filterModel);
        Optional<ExportModel> result = exportController.showDialog(mainWindow.frame, "Export");
        if (result.isEmpty()) {
            return;
        }

        mainWindow.startImportExport();
        ExportModel exportModel = result.get();
        var loader = AppContext.getClass(RecipeLoader.class);
        try {
            new SwingWorker<Void, Integer>() {
                @Override
                protected Void doInBackground() throws Exception {
                    loader.exportRecipes(exportModel.path(), exportModel.filterModel());
                    // Thread.sleep(5000); // simulate 5 sec export - for development purposes
                    return null;
                }

                @Override
                protected void done() {
                    JOptionPane.showMessageDialog(mainWindow.frame, "Export completed!", "Info", JOptionPane.INFORMATION_MESSAGE);
                    mainWindow.finishImportExport();
                }
            }.execute();

        } catch (IllegalArgumentException exception) {
            JOptionPane.showMessageDialog(mainWindow.frame, exception.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            mainWindow.finishImportExport();
        }
    }
}
