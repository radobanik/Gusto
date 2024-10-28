package gusto.BL.models;

import gusto.BL.models.interfaces.IModel;
import gusto.COMMON.enums.BaseUnit;

public record UnitModel(int id,
                        String name,
                        BaseUnit baseUnit,
                        double quantityBaseUnit) implements IModel {
    public UnitModel(String name, BaseUnit baseUnit, double quantityBaseUnit) {
        this(IModel.CREATIONAL_ID, name, baseUnit, quantityBaseUnit);
    }
}
