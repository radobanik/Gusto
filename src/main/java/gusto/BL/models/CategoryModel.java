package gusto.BL.models;

import gusto.BL.models.interfaces.IModel;

public record CategoryModel(int id,
                            String name,
                            String color) implements IModel {
}
