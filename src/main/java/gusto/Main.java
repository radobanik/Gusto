package gusto;

import com.formdev.flatlaf.FlatLightLaf;
import gusto.app.config.ConfigLoader;
import gusto.app.view.MainWindow;
import gusto.business.facades.*;
import gusto.business.facades.factories.interfaces.FacadeFactory;
import gusto.business.facades.interfaces.RecipeFacade;
import gusto.business.loaders.RecipeLoader;
import gusto.business.models.RecipeImportOptionsModel;
import gusto.persistence.database.H2DbContext;
import gusto.persistence.database.interfaces.DbBackupManager;
import gusto.persistence.database.interfaces.DbContext;
import gusto.persistence.unitofwork.UnitOfWorkImpl;
import gusto.persistence.unitofwork.factories.interfaces.UnitOfWorkFactory;
import gusto.persistence.unitofwork.interfaces.UnitOfWork;

import javax.swing.*;
import java.awt.*;
import java.nio.file.Path;
import java.sql.Savepoint;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * The entry point of the application.
 */
public class Main {

    public static void main(String[] args) {

        initFlatLafLookAndFeel();

        EventQueue.invokeLater(() -> new MainWindow().show());
    }

    private static void initFlatLafLookAndFeel() {
        try {
            UIManager.setLookAndFeel(new FlatLightLaf());
        } catch (Exception ex) {
            Logger.getLogger(Main.class.getName()).log(Level.SEVERE, "Nimbus layout initialization failed", ex);
        }
    }
}
