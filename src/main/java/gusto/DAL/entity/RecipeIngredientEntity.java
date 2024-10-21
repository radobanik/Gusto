package gusto.DAL.entity;

public class RecipeIngredientEntity {
    private int id;
    private IngredientEntity ingredient;
    private RecipeEntity recipe;
    private double quantity;
    private UnitEntity unit;

    public RecipeIngredientEntity(int id, IngredientEntity ingredient, RecipeEntity recipe, double quantity, UnitEntity unit) {
        this.id = id;
        this.ingredient = ingredient;
        this.recipe = recipe;
        this.quantity = quantity;
        this.unit = unit;
    }

    public RecipeIngredientEntity(IngredientEntity ingredient, RecipeEntity recipe, double quantity, UnitEntity unit) {
        this.ingredient = ingredient;
        this.recipe = recipe;
        this.quantity = quantity;
        this.unit = unit;
    }

    public int getId() {
        return id;
    }

    public IngredientEntity getIngredient() {
        return ingredient;
    }

    public void setIngredient(IngredientEntity ingredient) {
        this.ingredient = ingredient;
    }

    public RecipeEntity getRecipe() {
        return recipe;
    }

    public void setRecipe(RecipeEntity recipe) {
        this.recipe = recipe;
    }

    public double getQuantity() {
        return quantity;
    }

    public void setQuantity(double quantity) {
        this.quantity = quantity;
    }

    public UnitEntity getUnit() {
        return unit;
    }

    public void setUnit(UnitEntity unit) {
        this.unit = unit;
    }
}
