package gusto.APP.actions;

import gusto.APP.utils.Icons;
import gusto.AppContext;
import gusto.BL.loaders.RecipeLoader;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;

public class ImportAction extends AbstractAction {

    public ImportAction() {
        super("Import", Icons.IMPORT_ICON);
        putValue(SHORT_DESCRIPTION, "Import data from a file");
        putValue(MNEMONIC_KEY, KeyEvent.VK_E);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
//        var loader = AppContext.getClass(RecipeLoader.class);
//        loader.importRecipes()//file, prepisat/pridat)
    }
}
