package gusto.business.models;

import gusto.business.models.interfaces.IModel;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record IngredientModel(int id,

                              @NotNull
                              @NotBlank(message = "Name must not be blank")
                              @Size(max = 100, message = "Name must not exceed 100 characters")
                              String name,

                              @Min(value = 1, message = "Kcal must be greater than 0")
                              int kcal) implements IModel {
    public IngredientModel(String name, int kcal) {
        this(IModel.CREATIONAL_ID, name, kcal);
    }
}
