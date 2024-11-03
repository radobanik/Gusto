package gusto.APP.controller;

import gusto.APP.model.ComboBoxModelAdapter;
import gusto.APP.model.SortedListModel;
import gusto.APP.utils.ModelGenerator;
import gusto.APP.view.dialogs.FilterDialog;
import gusto.BL.models.CategoryModel;
import gusto.BL.models.IngredientModel;
import gusto.BL.models.RecipeFilterModel;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import javax.swing.event.ListSelectionEvent;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.*;
import java.util.List;

public class FilterDialogController extends EntityDialogController<RecipeFilterModel, FilterDialog> {
    private final RecipeFilterModel filterModel;
    private final ComboBoxModelAdapter<CategoryModel> categoryAdapter;

    private final Set<IngredientModel> allItems = new TreeSet<>(Comparator.comparing(IngredientModel::name));
    private final SortedListModel<IngredientModel> availableItemsListModel = new SortedListModel<>(Comparator.comparing(IngredientModel::name));
    // private final DefaultListModel<IngredientModel> availableItemsListModel = new DefaultListModel<>();
    private final ArrayList<IngredientModel> selectedItems = new ArrayList<>();

    public FilterDialogController(RecipeFilterModel filterModel) {
        super(new FilterDialog());
        this.filterModel = filterModel;

        List<CategoryModel> categoryList = new ArrayList<>(new ModelGenerator().getCategories());
        categoryList.add(0, null);

        DefaultListModel<CategoryModel> categoryListModel = new DefaultListModel<>();
        categoryListModel.addAll(categoryList);

        categoryAdapter = new ComboBoxModelAdapter<>(categoryListModel);
        categoryAdapter.setSelectedItem(null);
        dialog.setCategoriesModel(categoryAdapter);

        JButton clearFilterButton = new JButton("Cancel filter");
        clearFilterButton.addActionListener(this::clearFilter);
        super.addButton(clearFilterButton);

        allItems.addAll(new ModelGenerator().getIngredients());
        availableItemsListModel.addAll(allItems);
        dialog.setAvailableIngredients(availableItemsListModel);
        dialog.setAvailableIngredientsSelectionListener(e -> selectSuggestedItem(e));
    }

    private void selectSuggestedItem(ListSelectionEvent e) {
        if (e.getValueIsAdjusting()) {
            return;
        }
        IngredientModel ingredient = dialog.getSelectedAvailableIngredient();
        if (ingredient != null) {
            availableItemsListModel.removeElement(ingredient);
            selectedItems.add(ingredient);

            JPanel itemPanel = new JPanel(new MigLayout("insets 2"));

            JLabel itemLabel = new JLabel(String.format("%s, %d kcal", ingredient.name(), ingredient.kcal()));
            JButton removeButton = new JButton(new ActionContainer("x"));
            removeButton.setSize(10, 10);
            itemPanel.add(removeButton, "grow");
            itemPanel.add(itemLabel, "grow");
            JPanel selectedItemsPanel = dialog.getSelectedItemsPanel();
            selectedItemsPanel.add(itemPanel);
            selectedItemsPanel.revalidate();
            selectedItemsPanel.repaint();
            removeButton.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    selectedItems.remove(ingredient);
                    availableItemsListModel.addElement(ingredient);
                    selectedItemsPanel.remove(itemPanel);
                    selectedItemsPanel.revalidate();
                    selectedItemsPanel.repaint();
                }
            });
        }
    }

    @Override
    public RecipeFilterModel getEntity() {
        return filterModel;
    }

    @Override
    public boolean validate() {
        return true;
    }

    public void clearFilter(ActionEvent event) {
        dialog.setPortionsFrom("");
        dialog.setPortionsTo("");
        dialog.setPreparationTimeFrom("");
        dialog.setPreparationTimeTo("");
        categoryAdapter.setSelectedItem(null);

        dialog.clearSelectedIngredients();
        availableItemsListModel.addAll(selectedItems);
        selectedItems.clear();
        dialog.getSelectedItemsPanel().repaint();
    }
}
