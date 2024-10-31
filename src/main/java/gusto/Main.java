package gusto;

import com.formdev.flatlaf.FlatLightLaf;
import gusto.APP.config.ConfigLoader;
import gusto.APP.view.MainWindow;
import gusto.BL.facades.CategoryFacade;
import gusto.BL.facades.factories.FacadeFactoryImpl;
import gusto.BL.facades.factories.interfaces.FacadeFactory;
import gusto.BL.models.CategoryModel;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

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



