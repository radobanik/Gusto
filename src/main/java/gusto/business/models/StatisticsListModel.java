package gusto.business.models;

public record StatisticsListModel(
        String categoryName,
        String categoryColor,
        int recipeCount,
        double percentage) {
}
