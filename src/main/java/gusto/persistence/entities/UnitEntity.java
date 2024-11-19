package gusto.persistence.entities;


import gusto.common.enums.BaseUnit;
import gusto.persistence.entities.interfaces.IEntity;

public record UnitEntity(int id,
                         String name,
                         BaseUnit baseUnit,
                         double quantityBaseUnit,
                         boolean isBaseUnit) implements IEntity {

    public UnitEntity(String name, BaseUnit baseUnit, double quantityBaseUnit, boolean isBaseUnit) {
        this(IEntity.CREATIONAL_ID, name, baseUnit, quantityBaseUnit, isBaseUnit);
    }
}