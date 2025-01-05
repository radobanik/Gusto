package gusto.app.actions;

import gusto.app.controller.ExportController;
import gusto.app.model.tableModels.RecipeTableModel;
import gusto.app.utils.Icons;
import gusto.app.view.MainWindow;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;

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
        mainWindow.startImportExport();
        exportController.showDialog(mainWindow.frame, "Export");
    }
}
