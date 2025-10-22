package gusto.app.view.panels;

import gusto.AppContext;
import gusto.app.actions.AddAction;
import gusto.app.actions.DeleteAction;
import gusto.app.actions.EditAction;
import gusto.app.actions.RecipeDetailAction;
import gusto.app.controller.FilterDialogController;
import gusto.app.controller.RecipeDetailDialogController;
import gusto.app.model.tableModels.RecipeTableModel;
import gusto.app.renderers.DoubleRenderer;
import gusto.app.renderers.RecipeCategoryRenderer;
import gusto.business.facades.RecipeFacadeImpl;
import gusto.business.models.CategoryModel;
import gusto.business.models.RecipeFilterModel;

import javax.swing.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Optional;

/**
 * Panel for Recipe tab
 */
public class RecipePanel extends MainPanel {
    private final RecipeTableModel recipeTableModel;

    public RecipePanel(RecipeTableModel model, JFrame frame) {
        super(frame);
        this.recipeTableModel = model;

        var table = new BasePanelTable(model);
        table.getSelectionModel().addListSelectionListener(this::rowSelectionChanged);
        table.addMouseListener(new MouseAdapter() {

            @Override
            public void mousePressed(MouseEvent e) {
                if (SwingUtilities.isRightMouseButton(e)) {
                    table.clearSelection();
                    int row = table.rowAtPoint(e.getPoint());
                    table.setRowSelectionInterval(row, row);
                }
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && table.getSelectionModel().getSelectedItemsCount() == 1) {
                    var instance = model.getRecipe(table.convertRowIndexToModel(table.getSelectedRow()));
                    var detailInstance = AppContext.getClass(RecipeFacadeImpl.class).getByName(instance.name()).discardError().get();
                    var recipeDetail = new RecipeDetailDialogController(detailInstance);
                    recipeDetail.showDialog(frame, "Recipe detail");
                } else {
                    RecipePanel.this.rowClicked(e, table);
                }
            }
        });
        table.setDefaultRenderer(CategoryModel.class, new RecipeCategoryRenderer());
        table.setDefaultRenderer(Double.class, new DoubleRenderer());
        this.tableScrollPane = new JScrollPane(table);
        setTableUnselect(table);

        this.addAction = new AddAction(this, model, frame);
        toolBar.add(this.addAction);
        this.editAction = new EditAction(table, this);
        this.editAction.setEnabled(false);
        toolBar.add(this.editAction);
        this.deleteAction = new DeleteAction(this, table);
        this.deleteAction.setEnabled(false);
        toolBar.add(deleteAction);

        this.popupMenu.addSeparator();
        this.popupMenu.add(new RecipeDetailAction(table));


        table.setComponentPopupMenu(popupMenu);

        table.setAutoCreateRowSorter(true);
        table.getRowSorter().toggleSortOrder(0);

        var filterButton = getFilterButton();
        toolBar.add(filterButton);

        var cancelFilterButton = new JButton("Cancel Filter");
        cancelFilterButton.addActionListener(e -> this.recipeTableModel.resetFilter());
        toolBar.add(cancelFilterButton);

        SpringLayout sl = (SpringLayout) this.getLayout();
        organizeUI(sl);
    }

    private JButton getFilterButton() {
        var filterButton = new JButton("Filter recipes");
        filterButton.addActionListener(e -> {
            var dialogController = FilterDialogController.build();
            dialogController.setModel(this.recipeTableModel.filterModel);
            Optional<RecipeFilterModel> newFilterModel = dialogController.showDialog(frame, "Filter");

            if (newFilterModel.isPresent()) {
                this.recipeTableModel.filterModel = newFilterModel.get();
                this.recipeTableModel.hasFilter = true;
                this.recipeTableModel.refresh();
            }
        });
        return filterButton;
    }

    @Override
    public void refresh() {
        super.refresh();

        if (recipeTableModel != null) {
            this.recipeTableModel.refresh();
        }
    }
}
