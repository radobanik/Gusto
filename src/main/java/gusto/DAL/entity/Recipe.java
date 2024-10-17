package gusto.DAL.entity;

import java.util.ArrayList;
import java.util.List;

public class Recipe {
    private int id;
    private String name;
    private List<Ingredient> ingredients;
    private Category category;
    private String instructions;

    public Recipe(String name, List<Ingredient> ingredients, Category category, String instructions) {
        this.name = name;
        this.ingredients = ingredients;
        this.category = category;
        this.instructions = instructions;
    }

    public Recipe(int id, String name, List<Ingredient> ingredients, Category category, String instructions) {
        this.id = id;
        this.name = name;
        this.ingredients = ingredients;
        this.category = category;
        this.instructions = instructions;
    }

    public String getName() {
        return name;
    }

    public int getId() {
        return id;
    }

    public List<Ingredient> getIngredients() {
        return ingredients;
    }

    public Category getCategory() {
        return category;
    }

    public String getInstructions() {
        return instructions;
    }

    public void setName(String newName) {
        name = newName;
    }

    public void addIngredient(Ingredient newIngredient) {
        ingredients.add(newIngredient);
    }

    public void removeIngredient(Ingredient ingredient) {
        ingredients.remove(ingredient);
    }

    public void setIngredients(List<Ingredient> newIngredients) {
        ingredients = new ArrayList<>(newIngredients);
    }

    public void setCategory(Category newCategory) {
        category = newCategory;
    }

    public void setInstructions(String newInstructions) {
        instructions = newInstructions;
    }
}
