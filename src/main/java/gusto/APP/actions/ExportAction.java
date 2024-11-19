package gusto.APP.actions;

import gusto.APP.controller.ExportController;
import gusto.APP.utils.Icons;
import gusto.business.models.RecipeFilterModel;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.Optional;

public class ExportAction extends AbstractAction {

    public ExportAction() {
        super("Export", Icons.EXPORT_ICON);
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

        exportController.showDialog(null, "Export");
    }
}
