package gusto.BL.facades;

import gusto.BL.facades.interfaces.IStatisticsFacade;
import gusto.BL.mappers.RecipeMapper;
import gusto.BL.models.StatisticsDetailModel;
import gusto.BL.models.StatisticsListModel;
import gusto.DAL.database.interfaces.DbContext;
import gusto.DAL.repository.RecipeRepositoryImpl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class StatisticsFacade implements IStatisticsFacade {

    private final RecipeMapper recipeMapper;
    private final RecipeRepositoryImpl recipeRepository;

    private final DbContext dbContext;

    StatisticsFacade(DbContext dbContext) {
        this.dbContext = dbContext;
        this.recipeMapper = RecipeMapper.INSTANCE;
        this.recipeRepository = new RecipeRepositoryImpl(dbContext);
    }

    public List<StatisticsListModel> getRecipeCountByCategory() {
        Map<String, Integer> categoryCount = new HashMap<>();
        var recipes = recipeMapper.toDetailModelList(recipeRepository.getAll());

        // Count recipes by category
        for (var recipe : recipes) {
            String categoryName = recipe.category().name();
            categoryCount.put(categoryName, categoryCount.getOrDefault(categoryName, 0) + 1);
        }

        // Calculate total number of recipes
        int totalRecipes = recipes.size();
        List<StatisticsListModel> categoryStats = new ArrayList<>();

        // Create statistics models for each category
        for (Map.Entry<String, Integer> entry : categoryCount.entrySet()) {
            String categoryName = entry.getKey();
            int count = entry.getValue();
            double percentage = totalRecipes > 0 ? ((double) count / totalRecipes) * 100 : 0.0; // Prevent division by zero
            categoryStats.add(new StatisticsListModel(0, categoryName, count, percentage));
        }

        return categoryStats;
    }

    public StatisticsDetailModel getStatisticsDetail() {
        List<StatisticsListModel> categoryStats = getRecipeCountByCategory();
        return new StatisticsDetailModel(0, categoryStats); //TODO ID set to 0 for now
    }
}
