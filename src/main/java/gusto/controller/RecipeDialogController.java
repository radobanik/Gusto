package gusto.controller;

import gusto.DAL.entity.Category;
import gusto.DAL.entity.Ingredient;
import gusto.DAL.entity.Recipe;
import gusto.DAL.entity.Unit;
import gusto.model.ComboBoxModelAdapter;
import gusto.model.IngredientsTableModel;
import gusto.utils.utils;
import gusto.view.dialogs.RecipeDialog;

import javax.swing.*;
import java.awt.event.ItemEvent;
import java.util.List;

public class RecipeDialogController extends EntityDialogController<Recipe, RecipeDialog> {
    private final Recipe recipe;
    private final ComboBoxModel<Category> categoryModel;
    private final IngredientsTableModel ingredientsTableModel;

    public RecipeDialogController(Recipe recipe, ListModel<Category> categoryModel) {
        super(new RecipeDialog());
        this.recipe = recipe;
        this.categoryModel = new ComboBoxModelAdapter<>(categoryModel);
        this.ingredientsTableModel = new IngredientsTableModel(recipe.getIngredients());
        setValues();
    }

    private void setValues() {
        dialog.setName(recipe.getName());

        dialog.setComboBox(categoryModel);
        categoryModel.setSelectedItem(recipe.getCategory());
        dialog.setComboBoxListener(this::changeColor);
        dialog.setColor(utils.hexToColorConvertor(recipe.getCategory().getColor()));

        dialog.setTable(ingredientsTableModel);

        dialog.setInstructions(recipe.getInstructions());
    }

    @Override
    public Recipe getEntity() {
        return null;
    }

    @Override
    public boolean validate() {
        return true;
    }

    public void changeColor(ItemEvent item) {
        System.out.println("Hey");
        Category category = (Category) item.getItem();
        dialog.setColor(utils.hexToColorConvertor("#058c27a9"));
    }

}
