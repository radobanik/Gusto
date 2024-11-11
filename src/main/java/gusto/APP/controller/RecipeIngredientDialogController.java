package gusto.APP.controller;

import com.github.sviperll.result4j.Result;
import gusto.APP.model.ComboBoxModelAdapter;
import gusto.APP.view.dialogs.RecipeIngredientDialog;
import gusto.BL.facades.factories.interfaces.FacadeFactory;
import gusto.BL.facades.interfaces.ICategoryFacade;
import gusto.BL.facades.interfaces.IIngredientFacade;
import gusto.BL.facades.interfaces.IRecipeIngredientFacade;
import gusto.BL.facades.interfaces.IUnitFacade;
import gusto.BL.models.*;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Controller
public class RecipeIngredientDialogController extends DatabaseModelDialogController<RecipeIngredientModel, RecipeIngredientDialog> {
    private RecipeIngredientModel recipeIngredientModel = null;
    private RecipeListModel recipe = null;
    private final IRecipeIngredientFacade recipeIngredientFacade;
    private ComboBoxModel<IngredientModel> ingredientListModel;
    private ComboBoxModel<UnitModel> unitListModel;

    @Autowired
    public RecipeIngredientDialogController(FacadeFactory factory) {
        super(new RecipeIngredientDialog());
        recipeIngredientFacade = factory.createFacade(IRecipeIngredientFacade.class);

        dialog.setAddAction(new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                addAction();
            }
        });
    }

    public void setListModels(ListModel<IngredientModel> ingredientListModel, ListModel<UnitModel> unitListModel) {
        this.ingredientListModel = new ComboBoxModelAdapter<>(ingredientListModel);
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

            showWarning("Invalid recipe ingredient");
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
        IngredientDialogController idc = new IngredientDialogController(null);
        idc.showDialog(null, "New ingredient");
    }
}
