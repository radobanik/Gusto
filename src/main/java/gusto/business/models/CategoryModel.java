package gusto.business.models;

import gusto.business.models.interfaces.IModel;
import gusto.business.validation.base.NameValidation;
import gusto.business.validation.category.ColorValidation;
import jakarta.validation.GroupSequence;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@GroupSequence({CategoryModel.class, NameValidation.class, ColorValidation.class})
public record CategoryModel(int id,

                            @NotNull(groups = NameValidation.class)
                            @NotBlank(groups = NameValidation.class, message = "Name must not be blank")
                            @Size(groups = NameValidation.class, max = 100, message = "Name must not exceed 100 characters")
                            String name,

                            @NotNull(groups = ColorValidation.class)
                            @NotBlank(groups = ColorValidation.class, message = "Color must not be blank")
                            @Pattern(groups = ColorValidation.class, regexp = "^#[0-9A-Fa-f]{6}$", message = "Color must be in the format #RRGGBB")
                            String color) implements IModel {
    public CategoryModel(String name, String color) {
        this(IModel.CREATIONAL_ID, name, color);
    }
}
