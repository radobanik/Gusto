package gusto;

import gusto.DAL.database.H2DbContext;
import gusto.DAL.entity.Category;
import gusto.DAL.entity.Ingredient;
import gusto.DAL.entity.Unit;
import gusto.DAL.repository.CategoryRepositoryImpl;
import gusto.DAL.repository.IngredientRepositoryImpl;
import gusto.DAL.repository.UnitRepositoryImpl;

/**
 * The entry point of the application.
 */
public class Main {

    private Main() {
        throw new AssertionError("This class is not intended for instantiation.");
    }

    public static void main(String[] args) {
        // TODO: Replace with your code
        System.out.println("Hello World!");


        H2DbContext.initializeDatabase();

        var unitRepo = new UnitRepositoryImpl();
        var categoryRepo = new CategoryRepositoryImpl();
        var ingredientRepo = new IngredientRepositoryImpl();

        var allUnits = unitRepo.getAll();
        var allCategories = categoryRepo.getAll();
        var allIngredients = ingredientRepo.getAll();

        var newCategory = new Category("Dezert", "Grenn");
        categoryRepo.add(newCategory);

        allCategories = categoryRepo.getAll();

        var ing = new Ingredient("maslo", 250, unitRepo.getById(1));
        ingredientRepo.add(ing);

        allIngredients = ingredientRepo.getAll();
    }
}
