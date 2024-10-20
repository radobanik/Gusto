package gusto;

import com.formdev.flatlaf.FlatLightLaf;
import gusto.view.MainWindow;
import javax.swing.*;
import java.awt.*;
import java.util.logging.Level;
import java.util.logging.Logger;

import gusto.BL.models.*;
import gusto.COMMON.enums.BaseUnit;
import gusto.DAL.database.H2DbContext;
import gusto.DAL.entity.CategoryEntity;
import gusto.DAL.entity.IngredientEntity;
import gusto.DAL.entity.UnitEntity;
import gusto.DAL.repository.CategoryRepositoryImpl;
import gusto.DAL.repository.IngredientRepositoryImpl;
import gusto.DAL.repository.UnitRepositoryImpl;
import gusto.controller.CategoryDialogController;
import gusto.controller.IngredientDialogController;
import gusto.model.UnitListModel;
import gusto.view.dialogs.CategoryDialog;
import gusto.view.dialogs.RecipeDialog;

import javax.swing.*;
import java.awt.*;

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



