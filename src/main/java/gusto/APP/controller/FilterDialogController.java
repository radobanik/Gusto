package gusto.APP.controller;

import com.github.sviperll.result4j.Result;
import com.sun.el.lang.FunctionMapperImpl;
import gusto.APP.model.ComboBoxModelAdapter;
import gusto.APP.model.SortedListModel;
import gusto.APP.utils.ModelGenerator;
import gusto.APP.utils.utils;
import gusto.APP.view.dialogs.FilterDialog;
import gusto.AppContext;
import gusto.BL.facades.factories.interfaces.FacadeFactory;
import gusto.BL.facades.interfaces.ICategoryFacade;
import gusto.BL.facades.interfaces.IIngredientFacade;
import gusto.BL.models.CategoryModel;
import gusto.BL.models.IngredientModel;
import gusto.BL.models.RecipeFilterModel;
import net.miginfocom.swing.MigLayout;
import org.mapstruct.ap.internal.model.source.Method;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Controller;

import javax.swing.*;
import javax.swing.event.ListSelectionEvent;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.*;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

@Controller
@Scope("prototype")
public class FilterDialogController extends ModelDialogController<RecipeFilterModel, FilterDialog> {
    private RecipeFilterModel filterModel = null;
    private ComboBoxModelAdapter<CategoryModel> categoryAdapter;
    private FacadeFactory factory;

    private final Set<IngredientModel> allIngredients = new TreeSet<>(Comparator.comparing(IngredientModel::name));
    private final SortedListModel<IngredientModel> availableItemsListModel = new SortedListModel<>(Comparator.comparing(IngredientModel::name));
    private final ArrayList<IngredientModel> selectedIngredients = new ArrayList<>();

    @Autowired
    private FilterDialogController(FacadeFactory factory) {
        super(new FilterDialog());
        this.factory = factory;

        JButton clearFilterButton = new JButton("Cancel filter");
        clearFilterButton.addActionListener(e -> clearFilter());
        super.addButton(clearFilterButton);
    }

    private void init() {
        setIngredients(factory.createFacade(IIngredientFacade.class));
        setCategories(factory.createFacade(ICategoryFacade.class));
    }

    public static FilterDialogController build() {
        FilterDialogController filterController = AppContext.getClass(FilterDialogController.class);
        filterController.init();
        return filterController;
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

    public void setModel(RecipeFilterModel filterModel) {
        this.filterModel = filterModel;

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
        List<Optional<Integer>> values = new ArrayList();
        values.add(null); values.add(null); values.add(null); values.add(null);
        String names[] = {"Portion from", "Portion to", "Preparation time from", "Preparation time to"};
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
