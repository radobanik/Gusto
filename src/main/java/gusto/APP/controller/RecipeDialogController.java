package gusto.APP.controller;

import com.github.sviperll.result4j.Result;
import gusto.APP.model.ComboBoxModelAdapter;
import gusto.APP.model.RecipeIngredientsTableModel;
import gusto.APP.utils.utils;
import gusto.APP.view.dialogs.RecipeDialog;
import gusto.AppContext;
import gusto.BL.facades.factories.FacadeFactoryImpl;
import gusto.BL.facades.factories.interfaces.FacadeFactory;
import gusto.BL.facades.interfaces.ICategoryFacade;
import gusto.BL.facades.interfaces.IIngredientFacade;
import gusto.BL.facades.interfaces.IRecipeFacade;
import gusto.BL.facades.interfaces.IUnitFacade;
import gusto.BL.models.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ItemEvent;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Controller
public class RecipeDialogController extends DatabaseModelDialogController<RecipeDetailModel, RecipeDialog> {
    private RecipeDetailModel recipeModel = null;
    private IRecipeFacade recipeFacade;
    private IIngredientFacade ingredientFacade;
    private FacadeFactory factory;
    private ComboBoxModel<CategoryModel> categoryListModel;
    private final DefaultListModel<UnitModel> units = new DefaultListModel<>();
    private RecipeIngredientsTableModel ingredientsTableModel;
    public static final int NOT_CREATED_RECIPE_INGREDIENT_ID = -1;

    @Autowired
    private RecipeDialogController(FacadeFactory factory) {
        super(new RecipeDialog());
        this.factory = factory;

        ingredientsTableModel = new RecipeIngredientsTableModel(new ArrayList<>(), true);
        dialog.setIngredientsTableModel(ingredientsTableModel);

        dialog.setAddAction(new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                addAction();
            }
        });
        dialog.setEditAction(new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                editAction();
            }
        });
    }

    private void init() {
        recipeFacade = factory.createFacade(IRecipeFacade.class);
        ingredientFacade = factory.createFacade(IIngredientFacade.class);

        setCategories(factory.createFacade(ICategoryFacade.class));
        setUnits(factory.createFacade(IUnitFacade.class));
    }

    public static RecipeDialogController build() {
        RecipeDialogController recipeController = AppContext.getClass(RecipeDialogController.class);
        recipeController.init();
        return recipeController;
    }
    private void setCategories(ICategoryFacade categoryFacade) {
        var categoryListModel = new DefaultListModel<CategoryModel>();

        var result = categoryFacade.getAll();
        if (!(result instanceof Result.Success<List<CategoryModel>, String> success)) {
            JOptionPane.showMessageDialog(dialog.getMainPanel(), "Not able to load categories", "Warning", JOptionPane.WARNING_MESSAGE);
        } else {
            categoryListModel.addAll(success.result());
        }

        this.categoryListModel = new ComboBoxModelAdapter<>(categoryListModel);
        dialog.setComboBox(this.categoryListModel);
        dialog.setComboBoxListener(this::changeColor);
    }

    private void setUnits(IUnitFacade unitFacade) {
        var result = unitFacade.getAll();
        if (!(result instanceof Result.Success<List<UnitModel>, String> success)) {
            JOptionPane.showMessageDialog(dialog.getMainPanel(), "Not able to load units", "Warning", JOptionPane.WARNING_MESSAGE);
        } else {
            units.addAll(success.result());
        }

        dialog.setUnitInlineEditor(units);
    }

    @Override
    protected RecipeDetailModel getEntity() {
        return recipeModel;
    }

    @Override
    public boolean validateAndSave() {
        return true;
    }

    @Override
    public boolean setModel(int id) {
        var result = recipeFacade.get(id);
        if (!(result instanceof Result.Success<RecipeDetailModel, String> success)) {
            return false;
        }

        recipeModel = success.result();

        dialog.setName(recipeModel.name());
        dialog.setDescription(recipeModel.description());

        categoryListModel.setSelectedItem(recipeModel.category());
        dialog.setColor(utils.hexToColorConvertor(recipeModel.category().color()));

        dialog.setPortions(recipeModel.portions());
        dialog.setTimeToPrepare(recipeModel.preparationTime());

        ingredientsTableModel = new RecipeIngredientsTableModel(recipeModel.recipeIngredients(), true);
        dialog.setIngredientsTableModel(ingredientsTableModel);

        dialog.setInstructions(recipeModel.instructions());
        return true;
    }

    public void changeColor(ItemEvent item) {
        CategoryModel category = (CategoryModel) item.getItem();
        dialog.setColor(utils.hexToColorConvertor(category.color()));
    }

    private ListModel<IngredientModel> getAvailableIngredients() {
        var result = ingredientFacade.getAll();
        List<IngredientModel> availableIngredients = new ArrayList<>();
        if (result instanceof Result.Success<List<IngredientModel>, String> success) {
            availableIngredients.addAll(success.result());
        }

        availableIngredients.removeAll(ingredientsTableModel.getList().stream().map(RecipeIngredientModel::ingredient).toList());
        DefaultListModel<IngredientModel> ingredientListModel = new DefaultListModel<>();
        ingredientListModel.addAll(availableIngredients);
        return ingredientListModel;
    }

    private void addAction() {
        var ridc = RecipeIngredientDialogController.build(getAvailableIngredients(), units);
        ridc.setRecipe(recipeModel);
        Optional<RecipeIngredientModel> result = ridc.showDialog(null, "Add ingredient");
        if (result.isEmpty()) {
            return;
        }

        RecipeIngredientModel recipeIngredient = result.get();
        ingredientsTableModel.addRow(recipeIngredient);
    }

    private void editAction() {
        JTable table = dialog.getIngredientsTable();
        RecipeIngredientModel recipeIngredientModel = ingredientsTableModel.getEntity(table.convertRowIndexToModel(table.getSelectedRow()));
        var ridc = RecipeIngredientDialogController.build(getAvailableIngredients(), units);
        ridc.setModel(recipeIngredientModel.id());
        ridc.setRecipe(recipeModel);
        ridc.showDialog(null, "Edit ingredient");
    }

    private void deleteAction() {
        // TODO: delete row
    }
}
