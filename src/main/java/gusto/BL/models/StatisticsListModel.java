package gusto.BL.models;

import gusto.BL.models.interfaces.IModel;

public record StatisticsListModel(
        int id,
        String categoryName,
        int recipeCount,
        double percentage) implements IModel {
}
