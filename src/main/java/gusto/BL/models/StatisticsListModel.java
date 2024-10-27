package gusto.BL.models;

import gusto.BL.models.interfaces.IModel;

public record StatisticsListModel(
        String categoryName,
        String categoryColor,
        int recipeCount,
        double percentage) {
}
