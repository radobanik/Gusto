package gusto.APP.controller;

import gusto.APP.model.ComboBoxModelAdapter;
import gusto.APP.model.RecipeIngredientsTableModel;
import gusto.APP.utils.utils;
import gusto.APP.view.dialogs.RecipeDialog;
import gusto.BL.models.*;
import gusto.COMMON.enums.BaseUnit;
import gusto.DAL.entity.CategoryEntity;
import gusto.DAL.entity.IngredientEntity;
import gusto.DAL.entity.RecipeEntity;
import gusto.DAL.entity.UnitEntity;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ItemEvent;
import java.util.ArrayList;
import java.util.List;

public class RecipeDialogController extends EntityDialogController<RecipeDetailModel, RecipeDialog> {
    private final RecipeDetailModel recipe;
    private final ComboBoxModel<CategoryModel> categoryModel;
    private final ListModel<IngredientModel> ingredientsListModel;
    private final ListModel<UnitModel> unitsListModel;
    private final RecipeIngredientsTableModel ingredientsTableModel;

    public RecipeDialogController(RecipeDetailModel recipe,
                                  ListModel<CategoryModel> categoryListModel,
                                  ListModel<IngredientModel> ingredientListModel,
                                  ListModel<UnitModel> unitsListModel) {
        super(new RecipeDialog());
        this.recipe = recipe;
        this.categoryModel = new ComboBoxModelAdapter<>(categoryListModel);
        this.ingredientsListModel = ingredientListModel;
        this.unitsListModel = unitsListModel;

        // TODO: When @Matej fixes RecipeDetailModel, remove code below and use List<RecipeIngredientModel>
        RecipeEntity re = new RecipeEntity("","", new ArrayList<>(), new CategoryEntity("", ""), "", 0, 0, null);
        this.ingredientsTableModel = new RecipeIngredientsTableModel(List.of(
                new RecipeIngredientModel(0, new IngredientEntity(0, "Maslo", 231), re, 50, new UnitEntity("Noha", BaseUnit.GRAM, 5)),
                new RecipeIngredientModel(1, new IngredientEntity(1, "Muka", 40), re, 50, new UnitEntity("Rožok", BaseUnit.GRAM, 3)),
                new RecipeIngredientModel(2, new IngredientEntity(2, "Vajcia", 190), re, 50, new UnitEntity("Vlas", BaseUnit.MILLILITER, 10))
        ));

        setValues();
    }

    private void setValues() {
        dialog.setName(recipe.name());

        dialog.setComboBox(categoryModel);
        categoryModel.setSelectedItem(recipe.category());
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

        dialog.setTable(ingredientsTableModel);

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
                null, ingredientsListModel, unitsListModel
        );
        ridc.showDialog(dialog.getMainPanel(), "Add ingredient");
    }

    private void editAction() {
        JTable table = dialog.getIngredientsTable();
        if (table.getSelectionModel().getSelectedItemsCount() != 1) {
            return;
        }

        RecipeIngredientModel recipeIngredientModel = ingredientsTableModel.getEntity(table.convertRowIndexToModel(table.getSelectedRow()));
        RecipeIngredientDialogController ridc = new RecipeIngredientDialogController(
                recipeIngredientModel,
                ingredientsListModel,
                unitsListModel
        );
        ridc.showDialog(dialog.getMainPanel(), "Edit ingredient");
    }

    private void deleteAction() {
        RecipeIngredientDialogController ridc = new RecipeIngredientDialogController(
                null, ingredientsListModel, unitsListModel
        );
        ridc.showDialog(dialog.getMainPanel(), "Add ingredient");
    }
}
