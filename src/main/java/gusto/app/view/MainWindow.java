package gusto.app.view;

import gusto.app.actions.ExportAction;
import gusto.app.actions.ImportAction;
import gusto.app.actions.QuitAction;
import gusto.app.model.tableModels.*;
import gusto.app.utils.Icons;
import gusto.app.view.interfaces.Refreshable;
import gusto.app.view.panels.*;
import gusto.business.facades.factories.FacadeFactoryImpl;
import gusto.business.facades.factories.interfaces.FacadeFactory;

import javax.swing.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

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
    private boolean importExportActive = false;
    private final Map<Integer, MainTableModel> tabModels = new HashMap<>();
    private final FacadeFactory facadeFactory;
    private final JMenu addMenu = new JMenu("Add");

    public MainWindow() {
        facadeFactory = new FacadeFactoryImpl();
        frame = createMainFrame();

        quitAction = new QuitAction();
        importAction = new ImportAction(this);
        exportAction = new ExportAction(this, (RecipeTableModel) tabModels.get(0));

        frame.setJMenuBar(createMenuBar());
        frame.pack();
    }

    private MainJFrame createMainFrame() {
        var frame = new MainJFrame("CookBook");

        tabModels.put(0, new RecipeTableModel(facadeFactory));
        tabModels.put(1, new IngredientTableModel(facadeFactory));
        tabModels.put(2, new CategoryTableModel(facadeFactory));
        tabModels.put(3, new UnitTableModel(facadeFactory));

        panels.add(new RecipePanel((RecipeTableModel) tabModels.get(0), frame));
        panels.add(new IngredientPanel((IngredientTableModel) tabModels.get(1), frame));
        panels.add(new CategoryPanel((CategoryTableModel) tabModels.get(2), frame));
        panels.add(new UnitPanel((UnitTableModel) tabModels.get(3), frame));
        panels.add(new StatisticsPanel());

        tabbedPane.add("Recipes", panels.get(0));
        tabbedPane.add("Ingredients", panels.get(1));
        tabbedPane.add("Categories", panels.get(2));
        tabbedPane.add("Units", panels.get(3));
        tabbedPane.add("Statistics", panels.get(4));
        tabbedPane.addChangeListener(e -> refresh());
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
            var dialog = model.getDialog(null, false);
            var instance = dialog.showDialog(null, "Add");
            instance.ifPresent(model::addRow);

            Refreshable panel = (Refreshable) panels.get(tabbedPane.getSelectedIndex());
            panel.refresh();
        });
        return addItem;
    }

    public void refresh() {
        // On active import/export user can work only with old entities - on export we can come up with better solution
        if (importExportActive) {
            return;
        }

        int selectedPanelIdx = tabbedPane.getSelectedIndex();
        boolean toRefresh = false;
        for (JPanel panel : panels) {
            if (panel instanceof MainPanel p) {
                toRefresh = toRefresh || p.consumeEdit();
            }
        }

        if (selectedPanelIdx >= 0 && selectedPanelIdx < panels.size() && (toRefresh || !(selectedPanelIdx == 0))) {
            if (selectedPanelIdx < tabModels.size()) {
                tabModels.get(selectedPanelIdx).refresh();
            }
            ((Refreshable) tabbedPane.getComponent(selectedPanelIdx)).refresh();
        }
    }

    public void show() {
        frame.setSize(1280, 720);
        frame.setLocationRelativeTo(null);
        frame.setResizable(false);
        frame.setVisible(true);
    }

    public void startImportExport() {
        importExportActive = true;

        importAction.setEnabled(false);
        exportAction.setEnabled(false);
        addMenu.setEnabled(false);

        for (JPanel panel : panels) {
            if (panel instanceof StatisticsPanel) {
                continue;
            }
            ((MainPanel) panel).blockUpdate(true);
        }
    }

    public void finishImportExport() {
        importExportActive = false;

        importAction.setEnabled(true);
        exportAction.setEnabled(true);
        addMenu.setEnabled(true);

        for (JPanel panel : panels) {
            if (panel instanceof StatisticsPanel) {
                continue;
            }
            ((MainPanel) panel).blockUpdate(false);
        }

        int selectedPanelIdx = tabbedPane.getSelectedIndex();
        if (selectedPanelIdx >= 0 && selectedPanelIdx < tabModels.size()) {
            tabModels.get(selectedPanelIdx).refresh();
            ((MainPanel) tabbedPane.getComponent(selectedPanelIdx)).refresh();
        }
    }
}
