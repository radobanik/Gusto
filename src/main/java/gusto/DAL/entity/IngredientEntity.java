package gusto.DAL.entity;

public class IngredientEntity {
    private int id;
    private String name;
    private double quantity;
    private UnitEntity unit;

    public IngredientEntity(String name, double quantity, UnitEntity unit) {
        this.name = name;
        this.quantity = quantity;
        this.unit = unit;
    }

    public IngredientEntity(int id, String name, double quantity, UnitEntity unit) {
        this.id = id;
        this.name = name;
        this.quantity = quantity;
        this.unit = unit;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public double getQuantity() {
        return quantity;
    }

    public UnitEntity getUnit() {
        return unit;
    }

    public void setName(String newName) {
        name = newName;
    }

    public void setQuantity(double newQuantity) {
        quantity = newQuantity;
    }

    public void setUnit(UnitEntity newUnit) {
        unit = newUnit;
    }
}
