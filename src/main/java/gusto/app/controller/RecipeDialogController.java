package gusto.app.controller;

import com.github.sviperll.result4j.Result;
import gusto.AppContext;
import gusto.app.model.ComboBoxModelAdapter;
import gusto.app.model.RecipeIngredientsTableModel;
import gusto.app.utils.utils;
import gusto.app.view.dialogs.RecipeDialog;
import gusto.business.facades.RecipeFacadeImpl;
import gusto.business.facades.factories.interfaces.FacadeFactory;
import gusto.business.facades.interfaces.*;
import gusto.business.models.*;
import gusto.business.models.interfaces.IModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Controller;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ItemEvent;
import java.time.LocalDateTime;
import java.util.*;

@Controller
@Scope("prototype")
public class RecipeDialogController extends DatabaseModelDialogController<RecipeListModel, RecipeDialog> {
    public static final int NOT_CREATED_RECIPE_INGREDIENT_ID = -1;
    private final FacadeFactory factory;
    private final DefaultListModel<UnitModel> units = new DefaultListModel<>();
    private RecipeDetailModel recipeModel = null;
    private RecipeFacade recipeFacade;
    private IngredientFacade ingredientFacade;
    private RecipeIngredientFacade recipeIngredientFacade;
    private ComboBoxModel<CategoryModel> categoryListModel;
    private RecipeIngredientsTableModel ingredientsTableModel;
    private boolean updateBlocked = false;

    @Autowired
    private RecipeDialogController(FacadeFactory factory) {
        super(new RecipeDialog());
        this.factory = factory;

        setTableModel(new ArrayList<>(), true, false);
        dialog.setCalculateToBaseUnitsAction(new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent actionEvent) {
                calculateToBaseUnitsUpdate(dialog.getCalculateToBaseUnits());
            }
        });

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
        dialog.setDeleteAction(new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent actionEvent) {
                deleteAction();
            }
        });
    }

    public static RecipeDialogController build(boolean blockedUpdate) {
        RecipeDialogController recipeController = AppContext.getClass(RecipeDialogController.class);
        recipeController.init();
        recipeController.ok.setEnabled(!blockedUpdate);
        if (blockedUpdate) {
            recipeController.dialog.blockUpdate();
        }

        recipeController.updateBlocked = blockedUpdate;
        recipeController.setTableModel(recipeController.ingredientsTableModel.getList(), !blockedUpdate, false);
        return recipeController;
    }

    private void init() {
        recipeFacade = factory.createFacade(RecipeFacade.class);
        ingredientFacade = factory.createFacade(IngredientFacade.class);
        recipeIngredientFacade = factory.createFacade(RecipeIngredientFacade.class);

        setCategories(factory.createFacade(CategoryFacade.class));
        setUnits(factory.createFacade(UnitFacade.class));
    }

    private void setCategories(CategoryFacade categoryFacade) {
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

    private void setUnits(UnitFacade unitFacade) {
        var result = unitFacade.getAll();
        if (!(result instanceof Result.Success<List<UnitModel>, String> success)) {
            JOptionPane.showMessageDialog(dialog.getMainPanel(), "Not able to load units", "Warning", JOptionPane.WARNING_MESSAGE);
        } else {
            units.addAll(success.result());
        }

        dialog.setUnitInlineEditor(units);
    }

    @Override
    protected RecipeListModel getEntity() {
        return new RecipeListModel(recipeModel.id(), recipeModel.name(), recipeModel.category(), recipeModel.description(), recipeModel.portions(), recipeModel.preparationTime());
    }

    @Override
    public boolean validateAndSave() {
        String name = dialog.getName();
        String description = dialog.getDescription();
        CategoryModel category = (CategoryModel) categoryListModel.getSelectedItem();
        int portions = dialog.getPortions();
        int timeToPrepare = dialog.getTimeToPrepare();
        String instructions = dialog.getInstructions();

        RecipeDetailModel model;
        Result<RecipeDetailModel, List<String>> result;
        if (Objects.isNull(recipeModel)) {
            model = new RecipeDetailModel(name, description, null, category, category != null ? category.id() : IModel.EMPTY_ID, instructions, portions, timeToPrepare, LocalDateTime.now());
            result = recipeFacade.save(model);
        } else {
            model = new RecipeDetailModel(recipeModel.id(), name, description, null, category, category != null ? category.id() : IModel.EMPTY_ID, instructions, portions, timeToPrepare, LocalDateTime.now());
            result = recipeFacade.update(model);
        }

        if (result instanceof Result.Error<RecipeDetailModel, List<String>> error) {
            showWarning(error.error().get(0));
            return false;
        }

        model = ((Result.Success<RecipeDetailModel, List<String>>) result).result();
        if (!Objects.isNull(recipeModel)) {
            this.recipeModel = model;
            return true;
        }

        this.recipeModel = model;
        RecipeListModel rlm = new RecipeListModel(model.id(), model.name(), model.category(), model.description(), model.portions(), model.preparationTime());
        boolean wasSaveError = false;
        for (var ri : ingredientsTableModel.getList()) {
            var ingredientResult = recipeIngredientFacade.save(new RecipeIngredientModel(
                    ri.ingredient(), ri.ingredientId(), rlm, rlm.id(), ri.quantity(), ri.unit(), ri.unitId()));
            wasSaveError = wasSaveError || (ingredientResult instanceof Result.Error<RecipeIngredientModel, List<String>>);
        }

        if (wasSaveError) {
            showWarning("Some ingredient was not able to save. Recipe is created");
        }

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

        setTableModel(recipeModel.recipeIngredients(), true, false);
        dialog.setTotalNutritionValue(RecipeFacadeImpl.getOverallNutritionValue(ingredientsTableModel.getList()));

        dialog.setInstructions(recipeModel.instructions());
        return true;
    }

    public void changeColor(ItemEvent item) {
        CategoryModel category = (CategoryModel) item.getItem();
        dialog.setColor(utils.hexToColorConvertor(category.color()));
    }

    private List<IngredientModel> getAvailableIngredients() {
        var result = ingredientFacade.getAll();
        List<IngredientModel> availableIngredients = new ArrayList<>();
        if (result instanceof Result.Success<List<IngredientModel>, String> success) {
            availableIngredients.addAll(success.result());
        }

        availableIngredients.removeAll(ingredientsTableModel.getList().stream().map(RecipeIngredientModel::ingredient).toList());
        return availableIngredients;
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
        dialog.setTotalNutritionValue(RecipeFacadeImpl.getOverallNutritionValue(ingredientsTableModel.getList()));
    }

    public boolean updateInlineEdit(RecipeIngredientModel recipeIngredient) {
        if (!Objects.isNull(recipeModel)) {
            var result = recipeIngredientFacade.update(recipeIngredient);
            return result instanceof Result.Success<RecipeIngredientModel, List<String>>;
        }

        return true;
    }

    private void editAction() {
        JTable table = dialog.getIngredientsTable();
        RecipeIngredientModel recipeIngredientModel = ingredientsTableModel.getEntity(table.convertRowIndexToModel(table.getSelectedRow()));
        var availableIngredients = getAvailableIngredients();
        availableIngredients.add(recipeIngredientModel.ingredient());
        var ridc = RecipeIngredientDialogController.build(availableIngredients, units);
        if (Objects.isNull(recipeModel)) {
            ridc.setModel(recipeIngredientModel);
        } else {
            ridc.setModel(recipeIngredientModel.id());
        }
        ridc.setRecipe(recipeModel);
        Optional<RecipeIngredientModel> result = ridc.showDialog(null, "Edit ingredient");
        if (result.isEmpty()) {
            return;
        }

        ingredientsTableModel.updateRow(result.get(), ingredientsTableModel.getRowIndex(recipeIngredientModel));
        dialog.setTotalNutritionValue(RecipeFacadeImpl.getOverallNutritionValue(ingredientsTableModel.getList()));
    }

    private void deleteAction() {
        JTable table = dialog.getIngredientsTable();
        var rowIndecies = Arrays.stream(table.getSelectedRows())
                .mapToObj(table::convertRowIndexToModel)
                .sorted((a, b) -> Integer.compare(b, a))
                .toList();

        for (var rowIdx : rowIndecies) {
            if (!Objects.isNull(recipeModel)) {
                recipeIngredientFacade.delete(ingredientsTableModel.getEntity(rowIdx).id());
            }

            ingredientsTableModel.deleteRow(rowIdx);
        }

        dialog.setTotalNutritionValue(RecipeFacadeImpl.getOverallNutritionValue(ingredientsTableModel.getList()));
    }

    private void setTableModel(List<RecipeIngredientModel> recipeIngredients, boolean editable, boolean computeToBaseUnits) {
        ingredientsTableModel = new RecipeIngredientsTableModel(recipeIngredients, editable, computeToBaseUnits);
        if (editable) {
            ingredientsTableModel.setInlineEditListener(this::updateInlineEdit);
        }
        ingredientsTableModel.setSuccessfulInlineEditListener(() -> dialog.setTotalNutritionValue(RecipeFacadeImpl.getOverallNutritionValue(ingredientsTableModel.getList())));
        dialog.setIngredientsTableModel(ingredientsTableModel);
    }

    private void calculateToBaseUnitsUpdate(boolean calculateToBaseUnits) {
        if (calculateToBaseUnits) {
            setTableModel(ingredientsTableModel.getList(), false, true);
            dialog.setUnitRenderer(true);
        } else {
            setTableModel(ingredientsTableModel.getList(), !updateBlocked, false);
            dialog.setUnitRenderer(false);
        }
    }
}
