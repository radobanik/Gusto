package gusto.business.models;

import gusto.business.models.interfaces.IModel;
import gusto.business.validation.base.NameValidation;
import gusto.business.validation.unit.QuantityValidation;
import gusto.common.enums.BaseUnit;
import jakarta.validation.GroupSequence;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@GroupSequence({UnitModel.class, NameValidation.class, QuantityValidation.class})
public record UnitModel(int id,

                        @NotNull(groups = NameValidation.class)
                        @NotBlank(groups = NameValidation.class, message = "Name must not be blank")
                        @Size(groups = NameValidation.class, max = 100, message = "Name must not exceed 100 characters")
                        String name,

                        BaseUnit baseUnit,

                        @DecimalMin(groups = QuantityValidation.class, value = "0.0", inclusive = false, message = "Quantity base unit must be greater than 0")
                        double quantityBaseUnit,

                        boolean isBaseUnit) implements IModel {
    public UnitModel(String name, BaseUnit baseUnit, double quantityBaseUnit, boolean isBaseUnit) {
        this(IModel.CREATIONAL_ID, name, baseUnit, quantityBaseUnit, isBaseUnit);
    }
}
