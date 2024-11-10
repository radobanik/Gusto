package gusto.APP.controller;

import com.github.sviperll.result4j.Result;
import gusto.APP.model.ComboBoxModelAdapter;
import gusto.APP.model.SortedListModel;
import gusto.APP.utils.ModelGenerator;
import gusto.APP.utils.utils;
import gusto.APP.view.dialogs.FilterDialog;
import gusto.BL.facades.factories.interfaces.FacadeFactory;
import gusto.BL.facades.interfaces.ICategoryFacade;
import gusto.BL.facades.interfaces.IIngredientFacade;
import gusto.BL.models.CategoryModel;
import gusto.BL.models.IngredientModel;
import gusto.BL.models.RecipeFilterModel;
import net.miginfocom.swing.MigLayout;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

import javax.swing.*;
import javax.swing.event.ListSelectionEvent;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.*;
import java.util.List;

@Controller

public class FilterDialogController extends ModelDialogController<RecipeFilterModel, FilterDialog> {
    private RecipeFilterModel filterModel = null;
    private ComboBoxModelAdapter<CategoryModel> categoryAdapter;

    private final Set<IngredientModel> allIngredients = new TreeSet<>(Comparator.comparing(IngredientModel::name));
    private final SortedListModel<IngredientModel> availableItemsListModel = new SortedListModel<>(Comparator.comparing(IngredientModel::name));
    private final ArrayList<IngredientModel> selectedIngredients = new ArrayList<>();

    @Autowired
    public FilterDialogController(FacadeFactory factory) {
        super(new FilterDialog());

        setIngredients(factory.createFacade(IIngredientFacade.class));
        setCategories(factory.createFacade(ICategoryFacade.class));

        JButton clearFilterButton = new JButton("Cancel filter");
        clearFilterButton.addActionListener(e -> clearFilter());
        super.addButton(clearFilterButton);
    }

    private void setCategories(ICategoryFacade categoryFacade) {
        var result = categoryFacade.getAll();
        List<CategoryModel> categoryList = new ArrayList<>();
        if (result instanceof Result.Success<List<CategoryModel>, String> success) {
            categoryList.addAll(success.result());
        } else {
            JOptionPane.showMessageDialog(dialog.getMainPanel(), "Not able to load categories", "Warning", JOptionPane.WARNING_MESSAGE);
        }

        categoryList.add(0, null);

        DefaultListModel<CategoryModel> categoryListModel = new DefaultListModel<>();
        categoryListModel.addAll(categoryList);

        categoryAdapter = new ComboBoxModelAdapter<>(categoryListModel);
        categoryAdapter.setSelectedItem(null);
        dialog.setCategoriesModel(categoryAdapter);
    }

    private void setIngredients(IIngredientFacade ingredientFacade) {
        var result = ingredientFacade.getAll();
        if (result instanceof Result.Success<List<IngredientModel>, String> success) {
            allIngredients.addAll(success.result());
        } else {
            JOptionPane.showMessageDialog(dialog.getMainPanel(), "Not able to load ingredients", "Warning", JOptionPane.WARNING_MESSAGE);
        }

        availableItemsListModel.addAll(allIngredients);
        dialog.setAvailableIngredients(availableItemsListModel);
        dialog.setAvailableIngredientsSelectionListener(e -> {
            if (e.getValueIsAdjusting()) {
                return;
            }
            selectIngredient(dialog.getSelectedAvailableIngredient());
        });
    }
    private void selectIngredient(IngredientModel ingredient) {
        if (ingredient != null) {
            availableItemsListModel.removeElement(ingredient);
            selectedIngredients.add(ingredient);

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
            removeButton.addActionListener(e1 -> {
                selectedIngredients.remove(ingredient);
                availableItemsListModel.addElement(ingredient);
                selectedItemsPanel.remove(itemPanel);
                selectedItemsPanel.revalidate();
                selectedItemsPanel.repaint();
            });
        }
    }

    @Override
    protected RecipeFilterModel getEntity() {
        return filterModel;
    }

    public boolean setModel(RecipeFilterModel filterModel) {
        RecipeFilterModel oldFilterModel = this.filterModel;
        this.filterModel = filterModel;
        if (validateAndSave()) {
            setDialog();
            return true;
        }

        this.filterModel = oldFilterModel;
        return false;
    }

    private void setDialog() {
        clearFilter();
        for (IngredientModel ingredient : filterModel.recipe_ingredients()) {
            selectIngredient(ingredient);
        }

        categoryAdapter.setSelectedItem(filterModel.recipe_category());
        dialog.setPortionsFrom(utils.optionalToString(filterModel.portionsFrom()));
        dialog.setPortionsTo(utils.optionalToString(filterModel.portionsTo()));
        dialog.setPreparationTimeFrom(utils.optionalToString(filterModel.preparationTimeFrom()));
        dialog.setPreparationTimeTo(utils.optionalToString(filterModel.preparationTimeTo()));
    }

    @Override
    public boolean validateAndSave() {
        return false;
    }

    public void clearFilter() {
        dialog.setPortionsFrom("");
        dialog.setPortionsTo("");
        dialog.setPreparationTimeFrom("");
        dialog.setPreparationTimeTo("");
        categoryAdapter.setSelectedItem(null);

        dialog.clearSelectedIngredients();
        availableItemsListModel.addAll(selectedIngredients);
        selectedIngredients.clear();
        dialog.getSelectedItemsPanel().repaint();
    }
}
