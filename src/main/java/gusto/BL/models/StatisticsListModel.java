package gusto.BL.models;

public record StatisticsListModel(
        String categoryName,
        String categoryColor,
        int recipeCount,
        double percentage) {
}
