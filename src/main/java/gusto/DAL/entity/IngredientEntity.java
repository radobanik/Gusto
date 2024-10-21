package gusto.DAL.entity;

public class IngredientEntity {
    private int id;
    private String name;
    private int kcal;

    public IngredientEntity(int id, String name, int kcal) {
        this.id = id;
        this.name = name;
        this.kcal = kcal;
    }

    public IngredientEntity(String name, int kcal) {
        this.name = name;
        this.kcal = kcal;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String newName) {
        name = newName;
    }

    public int getKcal() {
        return kcal;
    }

    public void setKcal(int kcal) {
        this.kcal = kcal;
    }
}
