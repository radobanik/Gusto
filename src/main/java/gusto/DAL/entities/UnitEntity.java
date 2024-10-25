package gusto.DAL.entities;


import gusto.COMMON.enums.BaseUnit;
import gusto.DAL.entities.interfaces.IEntity;

public record UnitEntity(int id,
                         String name,
                         BaseUnit baseUnit,
                         double quantityBaseUnit) implements IEntity {

    public UnitEntity(String name, BaseUnit baseUnit, double quantityBaseUnit) {
        this(IEntity.CREATIONAL_ID, name, baseUnit, quantityBaseUnit);
    }
}