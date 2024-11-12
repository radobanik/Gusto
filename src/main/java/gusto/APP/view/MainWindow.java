package gusto.APP.view;

import gusto.APP.actions.ExportAction;
import gusto.APP.actions.ImportAction;
import gusto.APP.actions.QuitAction;
import gusto.APP.model.tableModels.*;
import gusto.APP.utils.Icons;
import gusto.APP.view.panels.*;
import gusto.BL.facades.RecipeFacade;
import gusto.BL.facades.factories.FacadeFactoryImpl;
import gusto.BL.facades.factories.interfaces.FacadeFactory;

import javax.swing.*;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Main window of CookBook app.
 */
public class MainWindow {
    public final MainJFrame frame;
    public final JMenuBar menuBar = new JMenuBar();
    public final JTabbedPane tabbedPane = new JTabbedPane();
    public final List<JPanel> panels = new ArrayList<>();

    public final Action quitAction;
    public final Action importAction;
    public final Action exportAction;

    private final Map<Integer, MainTableModel> tabModels = new HashMap<>();
    private final FacadeFactory facadeFactory;

    public MainWindow() {
        facadeFactory = new FacadeFactoryImpl();
        frame = createMainFrame();

        quitAction = new QuitAction();
        importAction = new ImportAction();
        exportAction = new ExportAction();

        frame.setJMenuBar(createMenuBar());
        frame.pack();
    }

    private MainJFrame createMainFrame() {
        var frame = new MainJFrame("CookBook");

        tabModels.put(0, new RecipeTableModel(facadeFactory));
        tabModels.put(1, new IngredientTableModel(facadeFactory));
        tabModels.put(2, new CategoryTableModel(facadeFactory));
        tabModels.put(3, new UnitTableModel(facadeFactory));

        var recipeFacade = facadeFactory.createFacade(RecipeFacade.class);
        panels.add(new RecipePanel((RecipeTableModel) tabModels.get(0), frame, facadeFactory));
        panels.add(new IngredientPanel((IngredientTableModel) tabModels.get(1), frame, facadeFactory));
        panels.add(new CategoryPanel((CategoryTableModel) tabModels.get(2), frame, facadeFactory));
        panels.add(new UnitPanel((UnitTableModel) tabModels.get(3), frame, facadeFactory));
        panels.add(new StatisticsPanel(facadeFactory));

        tabbedPane.add("Recipes", panels.get(0));
        tabbedPane.add("Ingredients", panels.get(1));
        tabbedPane.add("Categories", panels.get(2));
        tabbedPane.add("Units", panels.get(3));
        tabbedPane.add("Statistics", panels.get(4));
        tabbedPane.addChangeListener(new ChangeListener() {

            @Override
            public void stateChanged(ChangeEvent e) {
                for (var tableModel : tabModels.values()) {
                    tableModel.refresh();
                }
            }
        });
        frame.add(tabbedPane);

        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        return frame;
    }

    private JMenuBar createMenuBar() {
        var fileMenu = new JMenu("File");
        fileMenu.setMnemonic('F');

        fileMenu.add(importAction);
        fileMenu.add(exportAction);
        fileMenu.addSeparator();
        fileMenu.add(quitAction);

        menuBar.add(fileMenu);

        var addMenu = new JMenu("Add");
        addMenu.setMnemonic('A');
        var addRecipe = createAddMenuItem("Add Recipe", tabModels.get(0));
        addRecipe.setIcon(Icons.ADD_RECIPE);
        var addIngredient = createAddMenuItem("Add Ingredient", tabModels.get(1));
        addIngredient.setIcon(Icons.ADD_INGREDIENT);
        var addCategory = createAddMenuItem("Add Category", tabModels.get(2));
        addCategory.setIcon(Icons.ADD_CATEGORY);
        var addUnit = createAddMenuItem("Add Unit", tabModels.get(3));
        addUnit.setIcon(Icons.ADD_UNIT);

        addMenu.add(addCategory);
        addMenu.add(addIngredient);
        addMenu.add(addRecipe);
        addMenu.add(addUnit);
        menuBar.add(addMenu);
        return menuBar;
    }

    private JMenuItem createAddMenuItem(String name, MainTableModel model) {
        var addItem = new JMenuItem(name);
        addItem.addActionListener(e -> {
            var dialog = model.getDialog(null, null);
            var instance = dialog.showDialog(null, "Add");
            instance.ifPresent(model::addRow);

            var panel = MainWindow.this.panels.get(tabbedPane.getSelectedIndex());
            if (panel instanceof MainPanel) {
                ((MainPanel) panel).updateFooter();
            }
        });
        return addItem;
    }

    public void show() {
        frame.setSize(1280, 720);
        frame.setLocationRelativeTo(null);
        frame.setResizable(false);
        frame.setVisible(true);
    }
}
