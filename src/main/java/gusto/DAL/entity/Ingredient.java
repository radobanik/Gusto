package gusto.DAL.entity;

public class Ingredient {
    private int id;
    private String name;
    private double quantity;
    private Unit unit;

    public Ingredient(String name, double quantity, Unit unit) {
        this.name = name;
        this.quantity = quantity;
        this.unit = unit;
    }

    public Ingredient(int id, String name, double quantity, Unit unit) {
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

    public Unit getUnit() {
        return unit;
    }

    public void setName(String newName) {
        name = newName;
    }

    public void setQuantity(double newQuantity) {
        quantity = newQuantity;
    }

    public void setUnit(Unit newUnit) {
        unit = newUnit;
    }
}
