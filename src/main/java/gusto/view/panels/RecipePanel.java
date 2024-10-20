package gusto.view.panels;

import gusto.BL.facades.CategoryFacade;
import gusto.BL.facades.IngredientFacade;
import gusto.BL.models.CategoryModel;
import gusto.BL.models.IngredientModel;
import gusto.BL.models.RecipeDetailModel;
import gusto.BL.models.RecipeFilterModel;
import gusto.DAL.database.interfaces.DbContext;
import gusto.DAL.entity.CategoryEntity;
import gusto.controller.FilterDialogController;
import gusto.model.ModelType;
import gusto.model.RecipeIngredientsTableModel;
import gusto.model.RecipeTableModel;
import gusto.utils.ModelGenerator;

import javax.swing.*;
import javax.swing.event.ListSelectionEvent;
import java.awt.*;
import java.util.ArrayList;

public class RecipePanel extends MainPanel {
    private ModelGenerator modelGenerator = new ModelGenerator();

    /**
     * Panel used in JTabbedPane of MainFrame.
     */
    public RecipePanel() {
        super(ModelType.RECIPE);

        var filterButton = new JButton("Filter recipes");
        filterButton.addActionListener(e -> {

            var fModel = new RecipeFilterModel(modelGenerator.getIngredients(), modelGenerator.getCategories().get(0), 1, 2);
            var categoryLM = new DefaultListModel<CategoryModel>();
            categoryLM.add(0, modelGenerator.getCategories().get(0));
            categoryLM.add(1, modelGenerator.getCategories().get(1));

            var ingredientLM = new DefaultListModel<IngredientModel>();
            ingredientLM.add(0, modelGenerator.getIngredients().get(0));
            ingredientLM.add(1, modelGenerator.getIngredients().get(1));

            var dialogController = new FilterDialogController(fModel, categoryLM, ingredientLM);
            dialogController.showDialog(RecipePanel.this, "Filter");
        });
        toolBar.add(filterButton);

        var cancelFilterButton = new JButton("Cancel Filter");
        cancelFilterButton.addActionListener(e -> {
            // Code to execute
        });
        toolBar.add(cancelFilterButton);

        // Table
        var model = new RecipeTableModel(modelGenerator.getRecipes());
        var table = new JTable(model);
        table.getSelectionModel().addListSelectionListener(this::rowSelectionChanged);
        table.setAutoCreateRowSorter(true);
        var scrollPane = new JScrollPane(table);
        this.add(scrollPane);


        // Specification of component spans in UI layout
        SpringLayout sl = (SpringLayout) this.getLayout();
        sl.putConstraint(SpringLayout.NORTH, toolBar, 0, SpringLayout.NORTH, this);
        sl.putConstraint(SpringLayout.WEST, toolBar, 0, SpringLayout.WEST, this);
        sl.putConstraint(SpringLayout.EAST, toolBar, 0, SpringLayout.EAST, this);

        sl.putConstraint(SpringLayout.NORTH, scrollPane, 5, SpringLayout.SOUTH, toolBar);
        sl.putConstraint(SpringLayout.WEST, scrollPane, 5, SpringLayout.WEST, this);
        sl.putConstraint(SpringLayout.EAST, scrollPane, -5, SpringLayout.EAST, this);
        sl.putConstraint(SpringLayout.SOUTH, scrollPane, -5, SpringLayout.SOUTH, this);
    }

    private void rowSelectionChanged(ListSelectionEvent e) {
        var selectionModel = (DefaultListSelectionModel) e.getSource();

        this.editAction.setEnabled(selectionModel.getSelectedItemsCount() == 1);
        this.deleteAction.setEnabled(selectionModel.getSelectedItemsCount() >= 1);
    }

}
