package gusto.APP.controller;

import com.github.sviperll.result4j.Result;
import gusto.APP.model.ComboBoxModelAdapter;
import gusto.APP.view.dialogs.RecipeIngredientDialog;
import gusto.BL.facades.factories.interfaces.FacadeFactory;
import gusto.BL.facades.interfaces.ICategoryFacade;
import gusto.BL.facades.interfaces.IIngredientFacade;
import gusto.BL.facades.interfaces.IRecipeIngredientFacade;
import gusto.BL.facades.interfaces.IUnitFacade;
import gusto.BL.models.IngredientModel;
import gusto.BL.models.RecipeIngredientModel;
import gusto.BL.models.UnitModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.util.Objects;

@Controller
public class RecipeIngredientDialogController extends DatabaseModelDialogController<RecipeIngredientModel, RecipeIngredientDialog> {
    private RecipeIngredientModel recipeIngredientModel = null;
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

    @Override
    public boolean validateAndSave() {
        return true;
    }

    private void addAction() {
        IngredientDialogController idc = new IngredientDialogController(null);
        idc.showDialog(null, "New ingredient");
    }
}
