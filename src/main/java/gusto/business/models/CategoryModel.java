package gusto.business.models;

import gusto.business.models.interfaces.IModel;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CategoryModel(int id,

                            @NotNull
                            @NotBlank(message = "Name must not be blank")
                            @Size(max = 100, message = "Name must not exceed 100 characters")
                            String name,

                            @NotNull
                            @NotBlank(message = "Color must not be blank")
                            @Pattern(regexp = "^#[0-9A-Fa-f]{6}$", message = "Color must be in the format #RRGGBB")
                            String color) implements IModel {
    public CategoryModel(String name, String color) {
        this(IModel.CREATIONAL_ID, name, color);
    }
}
