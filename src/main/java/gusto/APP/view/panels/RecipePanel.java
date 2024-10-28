package gusto.APP.view.panels;

import gusto.APP.actions.AddAction;
import gusto.APP.actions.DeleteAction;
import gusto.APP.actions.EditAction;
import gusto.APP.controller.FilterDialogController;
import gusto.APP.model.tableModels.RecipeTableModel;
import gusto.BL.models.CategoryModel;
import gusto.BL.models.IngredientModel;
import gusto.BL.models.RecipeFilterModel;

import javax.swing.*;
import java.util.Optional;

public class RecipePanel extends MainPanel {

    /**
     * Panel used in JTabbedPane of MainFrame.
     */
    public RecipePanel() {
        super();

        // Table
        var model = new RecipeTableModel(modelGenerator.getRecipes());
        var table = new JTable(model);
        table.getSelectionModel().addListSelectionListener(this::rowSelectionChanged);
        table.setAutoCreateRowSorter(true);
        this.tableScrollPane = new JScrollPane(table);

        this.addAction = new AddAction(table);
        toolBar.add(this.addAction);
        this.editAction = new EditAction(table);
        this.editAction.setEnabled(false);
        toolBar.add(this.editAction);
        this.deleteAction = new DeleteAction(table);
        this.deleteAction.setEnabled(false);
        toolBar.add(deleteAction);

        table.setComponentPopupMenu(popupMenu);


        var filterButton = getFilterButton();
        toolBar.add(filterButton);

        var cancelFilterButton = new JButton("Cancel Filter");
        cancelFilterButton.addActionListener(e -> {
            // Code to execute
        });
        toolBar.add(cancelFilterButton);


        // Specification of component spans in UI layout
        SpringLayout sl = (SpringLayout) this.getLayout();

        organizeUI(sl);
    }

    private JButton getFilterButton() {
        var filterButton = new JButton("Filter recipes");
        filterButton.addActionListener(e -> {

            var fModel = new RecipeFilterModel(
                    modelGenerator.getIngredients(),
                    modelGenerator.getCategories().get(0),
                    Optional.of(1), Optional.empty(),
                    Optional.of(1), Optional.empty()
            );
            var categoryLM = new DefaultListModel<CategoryModel>();
            for (var category : modelGenerator.getCategories()) {
                categoryLM.addElement(category);
            }

            var ingredientLM = new DefaultListModel<IngredientModel>();
            for (var ingredient : modelGenerator.getIngredients()) {
                ingredientLM.addElement(ingredient);
            }

            var dialogController = new FilterDialogController(fModel);
            dialogController.showDialog(RecipePanel.this, "Filter");
        });
        return filterButton;
    }

}
