package gusto.APP.view;

import gusto.APP.actions.ExportAction;
import gusto.APP.actions.ImportAction;
import gusto.APP.actions.QuitAction;
import gusto.APP.view.panels.*;

import javax.swing.*;
import java.awt.*;

public class MainWindow {
    /**
     * Main window of CookBook app.
     */
    public final MainJFrame frame;

    /* Place for Actions */
    public final Action quitAction;
    public final Action importAction;
    public final Action exportAction;

    public MainWindow() {
        frame = createMainFrame();

        quitAction = new QuitAction();
        importAction = new ImportAction();
        exportAction = new ExportAction();

        frame.setJMenuBar(createMenuBar());
        frame.pack();
    }

    private MainJFrame createMainFrame() {
        var frame = new MainJFrame("CookBook");

        var tabs = new JTabbedPane();
        tabs.add("Recipes", new RecipePanel());
        tabs.add("Ingredients", new IngredientPanel());
        tabs.add("Categories", new CategoryPanel());
        tabs.add("Units", new UnitPanel());
        tabs.add("Statistics", new StatisticsPanel());
        frame.add(tabs);

        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        return frame;
    }

    private JMenuBar createMenuBar() {
        var menuBar = new JMenuBar();
        var fileMenu = new JMenu("File");
        fileMenu.setMnemonic('F');

        fileMenu.add(importAction);
        fileMenu.add(exportAction);
        fileMenu.addSeparator();
        fileMenu.add(quitAction);

        menuBar.add(fileMenu);
        return menuBar;
    }

    public void show() {
        frame.setSize(500, 500);
        frame.setMinimumSize(new Dimension(500, 500));
        frame.setMaximumSize(new Dimension(1280, 720));
        frame.setVisible(true);
    }
}
