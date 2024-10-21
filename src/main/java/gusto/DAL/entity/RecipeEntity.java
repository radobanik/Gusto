package gusto.DAL.entity;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class RecipeEntity {
    private int id;
    private String name;
    private String description;
    private List<IngredientEntity> ingredients;
    private CategoryEntity category;
    private String instructions;
    private int portions;
    private int preparationTime;
    private LocalDateTime lastChange;

    public RecipeEntity(String name, List<IngredientEntity> ingredients, CategoryEntity category, String instructions, int portions, int preparationTime) {
        this.name = name;
        //this.description = description; TODO add to ctor
        this.ingredients = ingredients;
        this.category = category;
        this.instructions = instructions;
        this.portions = portions;
        this.preparationTime = preparationTime;
    }

    public RecipeEntity(int id, String name, List<IngredientEntity> ingredients, CategoryEntity category, String instructions, int portions, int preparationTime) {
        this.id = id;
        this.name = name;
        //this.description = description; TODO add to ctor
        this.ingredients = ingredients;
        this.category = category;
        this.instructions = instructions;
        this.portions = portions;
        this.preparationTime = preparationTime;
    }

    public String getName() {
        return name;
    }

    public void setName(String newName) {
        name = newName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String newDescription) {
        description = newDescription;
    }

    public int getId() {
        return id;
    }

    public List<IngredientEntity> getIngredients() {
        return ingredients;
    }

    public void setIngredients(List<IngredientEntity> newIngredients) {
        ingredients = new ArrayList<>(newIngredients);
    }

    public CategoryEntity getCategory() {
        return category;
    }

    public void setCategory(CategoryEntity newCategory) {
        category = newCategory;
    }

    public String getInstructions() {
        return instructions;
    }

    public void setInstructions(String newInstructions) {
        instructions = newInstructions;
    }

    public int getPortions() {
        return portions;
    }

    public void setPortions(int newPortions) {
        portions = newPortions;
    }

    public int getPreparationTime() {
        return preparationTime;
    }

    public void setPreparationTime(int newPreparationTime) {
        preparationTime = newPreparationTime;
    }

    public LocalDateTime getLastChange() {
        return lastChange;
    }

    public void setLastChange(LocalDateTime change) {
        lastChange = change;
    }

    public void addIngredient(IngredientEntity newIngredient) {
        ingredients.add(newIngredient);
    }

    public void removeIngredient(IngredientEntity ingredient) {
        ingredients.remove(ingredient);
    }
}
