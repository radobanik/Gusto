package gusto.app.controller;

import com.github.sviperll.result4j.Result;
import gusto.AppContext;
import gusto.app.model.ComboBoxModelAdapter;
import gusto.app.model.SortedListModel;
import gusto.app.utils.utils;
import gusto.app.view.dialogs.FilterDialog;
import gusto.business.facades.factories.interfaces.FacadeFactory;
import gusto.business.facades.interfaces.CategoryFacade;
import gusto.business.facades.interfaces.IngredientFacade;
import gusto.business.models.CategoryModel;
import gusto.business.models.IngredientModel;
import gusto.business.models.RecipeFilterModel;
import net.miginfocom.swing.MigLayout;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Controller;

import javax.swing.*;
import java.util.*;
import java.util.function.Supplier;

@Controller
@Scope("prototype")
public class FilterDialogController extends ModelDialogController<RecipeFilterModel, FilterDialog> {
    private final Set<IngredientModel> allIngredients = new TreeSet<>(Comparator.comparing(IngredientModel::name));
    private final SortedListModel<IngredientModel> availableItemsListModel = new SortedListModel<>(Comparator.comparing(IngredientModel::name));
    private final ArrayList<IngredientModel> selectedIngredients = new ArrayList<>();
    private final FacadeFactory factory;
    private RecipeFilterModel filterModel = null;
    private ComboBoxModelAdapter<CategoryModel> categoryAdapter;

    @Autowired
    private FilterDialogController(FacadeFactory factory) {
        super(new FilterDialog());
        this.factory = factory;

        JButton clearFilterButton = new JButton("Clear filter");
        clearFilterButton.addActionListener(e -> clearFilter());
        super.addButton(clearFilterButton);
    }

    public static FilterDialogController build() {
        FilterDialogController filterController = AppContext.getClass(FilterDialogController.class);
        filterController.init();
        return filterController;
    }

    private void init() {
        setIngredients(factory.createFacade(IngredientFacade.class));
        setCategories(factory.createFacade(CategoryFacade.class));
    }

    private void setCategories(CategoryFacade categoryFacade) {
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

    private void setIngredients(IngredientFacade ingredientFacade) {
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

    public void setModel(RecipeFilterModel filterModel) {
        this.filterModel = filterModel;

        for (IngredientModel ingredient : filterModel.ingredients()) {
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
        List<Optional<Integer>> values = new ArrayList<>();
        values.add(null);
        values.add(null);
        values.add(null);
        values.add(null);
        String[] names = {"Portion from", "Portion to", "Preparation time from", "Preparation time to"};
        List<Supplier<String>> calls = List.of(dialog::getPortionsFrom, dialog::getPortionsTo, dialog::getPreparationTimeFrom, dialog::getPreparationTimeTo);

        for (int i = 0; i < calls.size(); i++) {
            try {
                String stringValue = calls.get(i).get();
                if (stringValue.isEmpty()) {
                    values.set(i, Optional.empty());
                } else {
                    values.set(i, Optional.of(Integer.parseInt(stringValue)));
                    if (values.get(i).get() < 0) {
                        showWarning(String.format("\"%s\" must be non negative integer", names[i]));
                        return false;
                    }
                }
            } catch (NumberFormatException e) {
                showWarning(String.format("\"%s\" must be non negative integer", names[i]));
                return false;
            }
        }

        filterModel = new RecipeFilterModel(
                selectedIngredients,
                (CategoryModel) categoryAdapter.getSelectedItem(),
                values.get(0), values.get(1), values.get(2), values.get(3)
        );

        return true;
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
