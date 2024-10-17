package gusto.DAL.entity;

import gusto.DAL.entity.enums.BaseUnit;

public class Unit {
    private int id;
    private String name;
    private BaseUnit baseUnit;
    private double quantityBaseUnit;

    public Unit(String name, BaseUnit baseUnit, double quantityBaseUnit) {
        this.name = name;
        this.baseUnit = baseUnit;
        this.quantityBaseUnit = quantityBaseUnit;
    }

    public Unit(int id, String name, BaseUnit baseUnit, double quantityBaseUnit) {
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

    public BaseUnit getBaseUnit() {
        return baseUnit;
    }

    public double getQuantityBaseUnit() {
        return quantityBaseUnit;
    }

    public void setName(String newName) {
        name = newName;
    }

    public void setBaseUnit(BaseUnit newBaseUnit) {
        baseUnit = newBaseUnit;
    }

    public void setQuantityBaseUnit(double newQuantityBaseUnit) {
        quantityBaseUnit = newQuantityBaseUnit;
    }
}