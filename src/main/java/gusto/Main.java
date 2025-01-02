package gusto;

import com.formdev.flatlaf.FlatLightLaf;
import gusto.app.view.MainWindow;
import gusto.business.facades.factories.FacadeFactoryImpl;
import gusto.business.facades.interfaces.UnitFacade;
import gusto.business.models.UnitModel;
import gusto.common.enums.BaseUnit;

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
        initBaseUnits();
        EventQueue.invokeLater(() -> new MainWindow().show());
    }

    private static void initFlatLafLookAndFeel() {
        try {
            UIManager.setLookAndFeel(new FlatLightLaf());
        } catch (Exception ex) {
            Logger.getLogger(Main.class.getName()).log(Level.SEVERE, "Nimbus layout initialization failed", ex);
        }
    }

    private static void initBaseUnits() {
        var f = new FacadeFactoryImpl().createFacade(UnitFacade.class);
        var res = f.getByName("Milliliter");
        if (res.isError()) {
            f.save(new UnitModel("Milliliter", BaseUnit.MILLILITER, 1, true));
        }

        res = f.getByName("Gram");
        if (res.isError()) {
            f.save(new UnitModel("Gram", BaseUnit.GRAM, 1, true));
        }

        res = f.getByName("Pieces");
        if (res.isError()) {
            f.save(new UnitModel("Pieces", BaseUnit.PIECES, 1, true));
        }
    }
}
