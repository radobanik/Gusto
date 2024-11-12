package gusto;

import com.formdev.flatlaf.FlatLightLaf;
import gusto.APP.config.ConfigLoader;
import gusto.APP.utils.ModelGenerator;
import gusto.APP.view.MainWindow;
import gusto.BL.facades.*;
import gusto.BL.facades.factories.interfaces.FacadeFactory;
import gusto.BL.loaders.RecipeLoader;
<<<<<<< HEAD
=======
import gusto.BL.models.RecipeDataModel;
import gusto.BL.models.RecipeImportOptionsModel;
>>>>>>> 0ae56dec05bad29fd69d89088fcab37630fb5196
import gusto.DAL.database.H2DbContext;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * The entry point of the application.
 */
public class Main {

    public static void main(String[] args) throws IOException {

        var dbContext = new H2DbContext(new ConfigLoader());
        dbContext.dropAllTables();
        dbContext.initializeDatabase();

//        var loader = AppContext.getClass(RecipeLoader.class);
        var facade = AppContext.getClass(FacadeFactory.class).createFacade(UnitFacade.class);

//        RecipeDataModel recipes;

        // use debug to see result (new units from json saved into the db)

//        var units = facade.getAll(); // see before
//
//        try {
//            recipes = loader.importRecipes("data/import_file.json");
//        } catch (Exception e) {
//            System.out.println(e.getMessage());
//        }
//
//        units = facade.getAll(); // see after

        // Lading of values from ModelGenerator into Database
        ModelGenerator mg = new ModelGenerator();
        for (var unit : mg.getUnits()) {
            facade.save(unit);
        }
        for (var ingredient : mg.getIngredients()) {
            var f = AppContext.getClass(FacadeFactory.class).createFacade(IngredientFacade.class);
            f.save(ingredient);
        }
        for (var category : mg.getCategories()) {
            var f = AppContext.getClass(FacadeFactory.class).createFacade(CategoryFacade.class);
            f.save(category);
        }
        for (var recipe : mg.getRecipes()) {
            var f = AppContext.getClass(FacadeFactory.class).createFacade(RecipeFacade.class);
            var fri = AppContext.getClass(FacadeFactory.class).createFacade(RecipeIngredientFacade.class);
            f.save(recipe);
            for (var recipeIngredient : recipe.recipeIngredients()) {
                fri.save(recipeIngredient);
            }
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
