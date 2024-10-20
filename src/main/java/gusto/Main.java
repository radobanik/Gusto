package gusto;

import gusto.BL.models.*;
import gusto.COMMON.enums.BaseUnit;
import gusto.DAL.database.H2DbContext;
import gusto.DAL.entity.CategoryEntity;
import gusto.DAL.entity.IngredientEntity;
import gusto.DAL.entity.UnitEntity;
import gusto.DAL.repository.CategoryRepositoryImpl;
import gusto.DAL.repository.IngredientRepositoryImpl;
import gusto.DAL.repository.UnitRepositoryImpl;
import gusto.controller.RecipeDialogController;
import gusto.controller.RecipeIngredientDialogController;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class Main {

    private Main() {
        throw new AssertionError("This class is not intended for instantiation.");
    }

    public static void main(String[] args) {
        // TODO: Replace with your code
        System.out.println("Hello World!");

        // Initialize the database, stays in Main
        var dbContext = new H2DbContext();
        dbContext.initializeDatabase();

        // Example usage of repositories
        // In controllers, repositories will be used for data access (all CRUD operations and more, see the interfaces)
        var unitRepo = new UnitRepositoryImpl(dbContext);
        var categoryRepo = new CategoryRepositoryImpl(dbContext);
        var ingredientRepo = new IngredientRepositoryImpl(dbContext);

        // Use a debugger to inspect the database contents at each step

        // Fetch and display all units, categories, and ingredients from the database
        var allUnits = unitRepo.getAll();
        var allCategories = categoryRepo.getAll();
        var allIngredients = ingredientRepo.getAll();

        // Add a new unit to the database
        var unit = new UnitEntity("pohar", BaseUnit.GRAM, 250);
        unitRepo.add(unit);

        // Fetch and display all units again to check if the new unit was added
        allUnits = unitRepo.getAll();

        // Add a new category to the database
        var newCategory = new CategoryEntity("Dezert", "Green");
        categoryRepo.add(newCategory);

        // Fetch and display all categories again to check if the new category was added
        allCategories = categoryRepo.getAll();

        // Add a new ingredient to the database
        var ing = new IngredientEntity("maslo", 250);
        ingredientRepo.add(ing);

        // Fetch and display all ingredients again to check if the new ingredient was added
        allIngredients = ingredientRepo.getAll();

        // Rerun the application to observe data persistence. Newly added records should remain in the database after each rerun.
        Frame frame = new Frame();
        JPanel panel = new JPanel();
        frame.add(panel);

        UnitModel a = new UnitModel(0, "A", BaseUnit.GRAM, 5);
        UnitModel b = new UnitModel(1, "B", BaseUnit.MILLILITER, 8.8);
        DefaultListModel<UnitModel> unitModel = new DefaultListModel<>();
        unitModel.addAll(List.of(a, b));

        IngredientModel c = new IngredientModel(0, "Maslo", 231);
        IngredientModel d = new IngredientModel(1, "Vajce", 195);
        DefaultListModel<IngredientModel> ingredientModel = new DefaultListModel<>();
        ingredientModel.addAll(List.of(c, d));

        CategoryModel e = new CategoryModel(0, "Polievky", "#548732ff");
        CategoryModel f = new CategoryModel(1, "Ryža", "#2463a4f5");
        DefaultListModel<CategoryModel> categoryModel = new DefaultListModel<>();
        categoryModel.addAll(List.of(e, f));

        // RecipeIngredientModel rim = new RecipeIngredientModel(0, null, null, 50, new UnitEntity("sda", BaseUnit.GRAM, 5));
        // RecipeIngredientDialogController ridc = new RecipeIngredientDialogController(rim, ingredientModel, unitModel);
        // ridc.showDialog(panel, "Recipe ingredient");

        RecipeDetailModel rdm = new RecipeDetailModel(0, "Receptik", null, categoryModel.elementAt(0), "Dobre dobre", "", 5, 7);
        RecipeDialogController rdc = new RecipeDialogController(rdm, categoryModel, ingredientModel, unitModel);
        rdc.showDialog(panel, "Recipe");
        // CategoryDialogController cdc = new CategoryDialogController(new Category("Cat", "#520f53a4"));
        // cdc.showDialog(panel, "Category");
    }
}
