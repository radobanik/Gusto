package gusto.app.controller;

import com.github.sviperll.result4j.Result;
import gusto.AppContext;
import gusto.app.model.ComboBoxModelAdapter;
import gusto.app.view.dialogs.RecipeIngredientDialog;
import gusto.business.facades.factories.interfaces.FacadeFactory;
import gusto.business.facades.interfaces.RecipeIngredientFacade;
import gusto.business.models.*;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Controller;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.util.List;
import java.util.Objects;

@Controller
@Scope("prototype")
public class RecipeIngredientDialogController extends DatabaseModelDialogController<RecipeIngredientModel, RecipeIngredientDialog> {
    private final FacadeFactory factory;
    private RecipeIngredientModel recipeIngredientModel = null;
    private RecipeListModel recipe = null;
    private RecipeIngredientFacade recipeIngredientFacade;
    private DefaultComboBoxModel<IngredientModel> ingredientListModel;
    private ComboBoxModel<UnitModel> unitListModel;

    @Autowired
    private RecipeIngredientDialogController(FacadeFactory factory) {
        super(new RecipeIngredientDialog());
        this.factory = factory;
        dialog.setAddAction(new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                addAction();
            }
        });
    }

    public static RecipeIngredientDialogController build(List<IngredientModel> availableIngredients, ListModel<UnitModel> unitListModel) {
        RecipeIngredientDialogController recipeIngredientController = AppContext.getClass(RecipeIngredientDialogController.class);
        recipeIngredientController.init();
        recipeIngredientController.setListModels(availableIngredients, unitListModel);
        return recipeIngredientController;
    }

    private void init() {
        recipeIngredientFacade = factory.createFacade(RecipeIngredientFacade.class);
    }

    private void setListModels(List<IngredientModel> availableIngredients, ListModel<UnitModel> unitListModel) {
        this.ingredientListModel = new DefaultComboBoxModel<>();
        this.ingredientListModel.addAll(availableIngredients);
        this.unitListModel = new ComboBoxModelAdapter<>(unitListModel);
        this.ingredientListModel.setSelectedItem(null);
        this.unitListModel.setSelectedItem(null);
        dialog.setIngredientModel(this.ingredientListModel);
        dialog.setUnitModel(this.unitListModel);
    }

    @Override
    public RecipeIngredientModel getEntity() {
        return recipeIngredientModel;
    }

    @Override
    public boolean setModel(int id) {
        var result = recipeIngredientFacade.get(id);
        if (!(result instanceof Result.Success<RecipeIngredientModel, String> success)) {
            return false;
        }

        recipeIngredientModel = success.result();
        dialog.setQuantity(recipeIngredientModel.quantity());
        ingredientListModel.setSelectedItem(recipeIngredientModel.ingredient());
        unitListModel.setSelectedItem(recipeIngredientModel.unit());
        return true;
    }

    public void setModel(RecipeIngredientModel recipeIngredientModel) {
        this.recipeIngredientModel = recipeIngredientModel;
        dialog.setQuantity(recipeIngredientModel.quantity());
        ingredientListModel.setSelectedItem(recipeIngredientModel.ingredient());
        unitListModel.setSelectedItem(recipeIngredientModel.unit());
    }

    public void setRecipe(RecipeDetailModel recipe) {
        if (recipe == null) {
            return;
        }

        this.recipe = new RecipeListModel(recipe.id(), recipe.name(), recipe.category(), recipe.description(), recipe.portions(), recipe.preparationTime());
    }

    @Override
    public boolean validateAndSave() {
        Double quantity;
        IngredientModel ingredient = (IngredientModel) ingredientListModel.getSelectedItem();
        UnitModel unit = (UnitModel) unitListModel.getSelectedItem();

        try {
            quantity = Double.parseDouble(dialog.getQuantity());
            if (quantity <= 0) {
                showWarning("Quantity must be positive number");
                return false;
            }
        } catch (NumberFormatException e) {
            showWarning("Quantity must be positive number");
            return false;
        }

        if (Objects.isNull(ingredient) || Objects.isNull(unit)) {
            showWarning("Ingredient and unit must be selected");
            return false;
        }

        RecipeIngredientModel recipeIngredientModel = createValidatedModel(ingredient, quantity, unit);

        if (!Objects.isNull(recipe)) {
            var result = Objects.isNull(this.recipeIngredientModel) ?
                    recipeIngredientFacade.save(recipeIngredientModel) :
                    recipeIngredientFacade.update(recipeIngredientModel);
            if (result instanceof Result.Success<RecipeIngredientModel, List<String>> success) {
                this.recipeIngredientModel = success.result();
                return true;
            }

            showWarning(((Result.Error<RecipeIngredientModel, List<String>>) result).error().get(0));
            return false;
        }

        this.recipeIngredientModel = recipeIngredientModel;
        return true;
    }

    @NotNull
    private RecipeIngredientModel createValidatedModel(IngredientModel ingredient, Double quantity, UnitModel unit) {
        int recipeId = Objects.isNull(recipe) ? RecipeDialogController.NOT_CREATED_RECIPE_INGREDIENT_ID : recipe.id();
        RecipeIngredientModel recipeIngredientModel;
        if (Objects.isNull(this.recipeIngredientModel) || Objects.isNull(recipe)) {
            recipeIngredientModel = new RecipeIngredientModel(ingredient, ingredient.id(),
                    recipe, recipeId, quantity, unit, unit.id());
        } else {
            recipeIngredientModel = new RecipeIngredientModel(this.recipeIngredientModel.id(), ingredient, ingredient.id(),
                    recipe, recipeId, quantity, unit, unit.id());
        }
        return recipeIngredientModel;
    }

    private void addAction() {
        IngredientDialogController idc = IngredientDialogController.build(false);
        var result = idc.showDialog(null, "New ingredient");
        if (result.isEmpty()) {
            return;
        }

        ingredientListModel.addElement(result.get());
    }
}
