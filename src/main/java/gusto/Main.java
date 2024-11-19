package gusto;

import com.formdev.flatlaf.FlatLightLaf;
import gusto.app.config.ConfigLoader;
import gusto.app.utils.ModelGenerator;
import gusto.app.view.MainWindow;
import gusto.business.facades.*;
import gusto.business.facades.factories.interfaces.FacadeFactory;
import gusto.persistence.database.H2DbContext;

import javax.swing.*;
import java.awt.*;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * The entry point of the application.
 */
public class Main {

    public static void main(String[] args) {

        var dbContext = new H2DbContext(new ConfigLoader());
        dbContext.dropAllTables(); // TODO: comment for db persistence
        dbContext.initializeDatabase();

        // Loading of values from ModelGenerator into Database
        ModelGenerator mg = new ModelGenerator();
        for (var unit : mg.getUnits()) {
            var f = AppContext.getClass(FacadeFactory.class).createFacade(UnitFacadeImpl.class);
            f.save(unit);
        }
        for (var ingredient : mg.getIngredients()) {
            var f = AppContext.getClass(FacadeFactory.class).createFacade(IngredientFacadeImpl.class);
            f.save(ingredient);
        }
        for (var category : mg.getCategories()) {
            var f = AppContext.getClass(FacadeFactory.class).createFacade(CategoryFacadeImpl.class);
            f.save(category);
        }
        for (var recipe : mg.getRecipes()) {
            var f = AppContext.getClass(FacadeFactory.class).createFacade(RecipeFacadeImpl.class);
            var fri = AppContext.getClass(FacadeFactory.class).createFacade(RecipeIngredientFacadeImpl.class);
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
