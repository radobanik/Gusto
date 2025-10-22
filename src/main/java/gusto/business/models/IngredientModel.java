package gusto.business.models;

import gusto.business.models.interfaces.IModel;
import gusto.business.validation.base.NameValidation;
import gusto.business.validation.ingredient.KcalValidation;
import jakarta.validation.GroupSequence;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@GroupSequence({IngredientModel.class, NameValidation.class, KcalValidation.class})
public record IngredientModel(int id,

                              @NotNull(groups = NameValidation.class)
                              @NotBlank(groups = NameValidation.class, message = "Name must not be blank")
                              @Size(groups = NameValidation.class, max = 100, message = "Name must not exceed 100 characters")
                              String name,

                              @Min(groups = KcalValidation.class, value = 1, message = "Kcal must be greater than 0")
                              int kcal) implements IModel {
    public IngredientModel(String name, int kcal) {
        this(IModel.CREATIONAL_ID, name, kcal);
    }
}
