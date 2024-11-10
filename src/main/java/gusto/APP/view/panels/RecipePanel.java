package gusto.APP.view.panels;

import gusto.APP.actions.AddAction;
import gusto.APP.actions.DeleteAction;
import gusto.APP.actions.EditAction;
import gusto.APP.controller.FilterDialogController;
import gusto.APP.controller.RecipeDetailDialogController;
import gusto.APP.controller.RecipeDialogController;
import gusto.APP.model.tableModels.RecipeTableModel;
import gusto.APP.renderers.RecipeCategoryRenderer;
import gusto.AppContext;
import gusto.BL.models.CategoryModel;
import gusto.BL.models.IngredientModel;
import gusto.BL.models.RecipeFilterModel;

import javax.swing.*;
import java.util.Optional;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Panel for Recipe tab
 */
public class RecipePanel extends MainPanel {

    public RecipePanel(RecipeTableModel model, JFrame frame) {
        super(frame);

        var table = new BasePanelTable(model);
        table.getSelectionModel().addListSelectionListener(this::rowSelectionChanged);
        table.addMouseListener(new MouseAdapter() {

            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && table.getSelectionModel().getSelectedItemsCount() == 1) {
                    // var recipeDetail = new RecipeDetailDialogController(model.getRecipe(table.convertRowIndexToModel(table.getSelectedRow())));
                    // recipeDetail.showDialog(null, "Recipe detail");
                }
                else {
                    RecipePanel.this.rowClicked(e, table);
                }
            }
        });
        table.setDefaultRenderer(CategoryModel.class, new RecipeCategoryRenderer());
        this.tableScrollPane = new JScrollPane(table);

        this.addAction = new AddAction(this, model, frame);
        toolBar.add(this.addAction);
        this.editAction = new EditAction(table);
        this.editAction.setEnabled(false);
        toolBar.add(this.editAction);
        this.deleteAction = new DeleteAction(this, table);
        this.deleteAction.setEnabled(false);
        toolBar.add(deleteAction);

        table.setComponentPopupMenu(popupMenu);

        table.setAutoCreateRowSorter(true);
        table.getRowSorter().toggleSortOrder(0);

        var filterButton = getFilterButton();
        toolBar.add(filterButton);

        var cancelFilterButton = new JButton("Cancel Filter");
        cancelFilterButton.addActionListener(e -> {
            // Code to execute when user cancels filtering
        });
        toolBar.add(cancelFilterButton);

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

            var dialogController = AppContext.getContext().getBean(FilterDialogController.class);
            dialogController.setModel(fModel);
            dialogController.showDialog(frame, "Filter");
        });
        return filterButton;
    }

}
