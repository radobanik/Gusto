package gusto.DAL.entity;

import java.util.ArrayList;
import java.util.List;

public class RecipeEntity {
    private int id;
    private String name;
    private List<IngredientEntity> ingredients;
    private CategoryEntity category;
    private String instructions;

    public RecipeEntity(String name, List<IngredientEntity> ingredients, CategoryEntity category, String instructions) {
        this.name = name;
        this.ingredients = ingredients;
        this.category = category;
        this.instructions = instructions;
    }

    public RecipeEntity(int id, String name, List<IngredientEntity> ingredients, CategoryEntity category, String instructions) {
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

    public List<IngredientEntity> getIngredients() {
        return ingredients;
    }

    public CategoryEntity getCategory() {
        return category;
    }

    public String getInstructions() {
        return instructions;
    }

    public void setName(String newName) {
        name = newName;
    }

    public void addIngredient(IngredientEntity newIngredient) {
        ingredients.add(newIngredient);
    }

    public void removeIngredient(IngredientEntity ingredient) {
        ingredients.remove(ingredient);
    }

    public void setIngredients(List<IngredientEntity> newIngredients) {
        ingredients = new ArrayList<>(newIngredients);
    }

    public void setCategory(CategoryEntity newCategory) {
        category = newCategory;
    }

    public void setInstructions(String newInstructions) {
        instructions = newInstructions;
    }
}
