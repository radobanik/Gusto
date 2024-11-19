package gusto.business.models;

import gusto.business.models.interfaces.IModel;
import gusto.common.enums.BaseUnit;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UnitModel(int id,

                        @NotNull
                        @NotBlank(message = "Name must not be blank")
                        @Size(max = 100, message = "Name must not exceed 100 characters")
                        String name,

                        BaseUnit baseUnit,

                        @DecimalMin(value = "0.0", inclusive = false, message = "Quantitive base unit must be greater than 0")
                        double quantityBaseUnit,

                        boolean isBaseUnit) implements IModel {
    public UnitModel(String name, BaseUnit baseUnit, double quantityBaseUnit, boolean isBaseUnit) {
        this(IModel.CREATIONAL_ID, name, baseUnit, quantityBaseUnit, isBaseUnit);
    }
}
