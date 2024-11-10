package gusto.APP.controller;

import gusto.APP.model.ComboBoxModelAdapter;
import gusto.APP.model.RecipeIngredientsTableModel;
import gusto.APP.utils.utils;
import gusto.APP.view.dialogs.RecipeDialog;
import gusto.BL.models.*;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ItemEvent;
import java.util.ArrayList;

public class RecipeDialogController extends EntityDialogController<RecipeDetailModel, RecipeDialog> {
    private final RecipeDetailModel recipe;
    private final ComboBoxModel<CategoryModel> categoryListModel;
    private final ListModel<IngredientModel> ingredientsListModel;
    private final ListModel<UnitModel> unitsListModel;
    private final RecipeIngredientsTableModel ingredientsTableModel;

    public RecipeDialogController(RecipeDetailModel recipe,
                                  ListModel<CategoryModel> categoryListModel,
                                  ListModel<IngredientModel> ingredientListModel,
                                  ListModel<UnitModel> unitsListModel) {
        super(new RecipeDialog());
        this.recipe = recipe;
        this.categoryListModel = new ComboBoxModelAdapter<>(categoryListModel);
        this.ingredientsListModel = ingredientListModel;
        this.unitsListModel = unitsListModel;

        recipe.recipeIngredients().addAll(recipe.recipeIngredients());
        recipe.recipeIngredients().addAll(recipe.recipeIngredients());
        recipe.recipeIngredients().addAll(recipe.recipeIngredients());
        recipe.recipeIngredients().addAll(recipe.recipeIngredients());
        this.ingredientsTableModel = new RecipeIngredientsTableModel(recipe.recipeIngredients(), true);
        setValues();
    }

    private void setValues() {
        dialog.setName(recipe.name());
        dialog.setDescription(recipe.description());

        dialog.setComboBox(categoryListModel);
        categoryListModel.setSelectedItem(recipe.category());
        dialog.setComboBoxListener(this::changeColor);
        dialog.setColor(utils.hexToColorConvertor(recipe.category().color()));

        dialog.setPortions(recipe.portions());
        dialog.setTimeToPrepare(recipe.preparationTime());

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

        dialog.setIngredientsTableModel(ingredientsTableModel);

        dialog.setInstructions(recipe.instructions());
    }

    @Override
    public RecipeDetailModel getEntity() {
        return recipe;
    }

    @Override
    public boolean validate() {
        var values = new ArrayList<>();
        values.add(!dialog.getName().isEmpty());
        values.add(dialog.getIngredientsTable().getSelectedColumns().length != 0);

        return !values.contains(false);
    }

    public void changeColor(ItemEvent item) {
        System.out.println("Hey");
        CategoryModel category = (CategoryModel) item.getItem();
        dialog.setColor(utils.hexToColorConvertor(category.color()));
    }

    private void addAction() {
        RecipeIngredientDialogController ridc = new RecipeIngredientDialogController(
                null,
                ingredientsListModel,
                unitsListModel
        );
        ridc.showDialog(null, "Add ingredient");
    }

    private void editAction() {
        JTable table = dialog.getIngredientsTable();

        RecipeIngredientModel recipeIngredientModel = ingredientsTableModel.getEntity(table.convertRowIndexToModel(table.getSelectedRow()));
        RecipeIngredientDialogController ridc = new RecipeIngredientDialogController(
                recipeIngredientModel,
                ingredientsListModel,
                unitsListModel
        );
        ridc.showDialog(null, "Edit ingredient");
    }

    private void deleteAction() {
        RecipeIngredientDialogController ridc = new RecipeIngredientDialogController(
                null, ingredientsListModel, unitsListModel
        );
        ridc.showDialog(null, "Add ingredient");
    }
}
