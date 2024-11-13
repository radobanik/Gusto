package gusto;

import com.formdev.flatlaf.FlatLightLaf;
import gusto.APP.config.ConfigLoader;
import gusto.APP.view.MainWindow;
import gusto.BL.facades.*;
import gusto.BL.facades.factories.interfaces.FacadeFactory;
import gusto.BL.loaders.RecipeLoader;
import gusto.BL.models.RecipeDataModel;
import gusto.BL.models.RecipeFilterModel;
import gusto.BL.models.RecipeImportOptionsModel;
import gusto.DAL.database.H2DbContext;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.util.Optional;
import java.util.logging.Filter;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * The entry point of the application.
 */
public class Main {

    public static void main(String[] args) throws IOException {

        var dbContext = new H2DbContext(new ConfigLoader());
        dbContext.dropAllTables(); // TODO: comment for db persistence
        dbContext.initializeDatabase();

        var loader = AppContext.getClass(RecipeLoader.class);
        var ff = AppContext.getClass(FacadeFactory.class);

        try {
             loader.importRecipes("data/import_file.json", new RecipeImportOptionsModel(true));

             // Check results in debug
             var units = ff.createFacade(UnitFacade.class).getAll();
             var categories = ff.createFacade(CategoryFacade.class).getAll();
             var ingredients = ff.createFacade(IngredientFacade.class).getAll();
             var recipes = ff.createFacade(RecipeFacade.class).getAll();
             var recipeIngredients = ff.createFacade(RecipeIngredientFacade.class).getAll();

             Integer value1 = 5;
             Integer value2 = 7;
             //loader.exportRecipes("data/export_file.json", new RecipeFilterModel(null, null, Optional.of(value1), Optional.of(value2), Optional.empty(), Optional.empty()));
             loader.exportRecipes("data/export_file.json", null);

        } catch (Exception e) {
            System.out.println(e.getMessage());
        }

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
