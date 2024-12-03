package gusto;

import com.formdev.flatlaf.FlatLightLaf;
import gusto.app.view.MainWindow;
import gusto.business.facades.interfaces.UnitFacade;
import gusto.business.models.UnitModel;
import gusto.common.enums.BaseUnit;
import gusto.persistence.database.interfaces.DbContext;

import javax.swing.*;
import java.awt.*;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * The entry point of the application.
 */
public class Main {

    public static void main(String[] args) {

        initFlatLafLookAndFeel();

        var facade = AppContext.getClass(UnitFacade.class);
        if (facade.getByName("Mililiter").discardError().isEmpty()) {
            facade.save(new UnitModel("Mililiter", BaseUnit.MILLILITER, 1, true));
        }
        if (facade.getByName("Gram").discardError().isEmpty()) {
            facade.save(new UnitModel("Gram", BaseUnit.GRAM, 1, true));
        }
        if (facade.getByName("Pieces").discardError().isEmpty()) {
            facade.save(new UnitModel("Pieces", BaseUnit.PIECES, 1, true));
        }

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
