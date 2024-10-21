package gusto.DAL.entity;


import gusto.COMMON.enums.BaseUnit;

public class UnitEntity {
    private int id;
    private String name;
    private BaseUnit baseUnit;
    private double quantityBaseUnit;

    public UnitEntity(String name, BaseUnit baseUnit, double quantityBaseUnit) {
        this.name = name;
        this.baseUnit = baseUnit;
        this.quantityBaseUnit = quantityBaseUnit;
    }

    public UnitEntity(int id, String name, BaseUnit baseUnit, double quantityBaseUnit) {
        this.id = id;
        this.name = name;
        this.baseUnit = baseUnit;
        this.quantityBaseUnit = quantityBaseUnit;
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

    public BaseUnit getBaseUnit() {
        return baseUnit;
    }

    public void setBaseUnit(BaseUnit newBaseUnit) {
        baseUnit = newBaseUnit;
    }

    public double getQuantityBaseUnit() {
        return quantityBaseUnit;
    }

    public void setQuantityBaseUnit(double newQuantityBaseUnit) {
        quantityBaseUnit = newQuantityBaseUnit;
    }
}