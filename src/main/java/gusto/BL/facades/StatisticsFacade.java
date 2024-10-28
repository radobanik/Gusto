package gusto.BL.facades;

import gusto.BL.facades.interfaces.IStatisticsFacade;
import gusto.BL.mappers.RecipeMapper;
import gusto.BL.models.CategoryCountModel;
import gusto.BL.models.RecipeDetailModel;
import gusto.BL.models.StatisticsDetailModel;
import gusto.BL.models.StatisticsListModel;
import gusto.DAL.repository.interfaces.CategoryRepository;
import gusto.DAL.repository.interfaces.RecipeRepository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class StatisticsFacade implements IStatisticsFacade {

    private final RecipeMapper recipeMapper;
    private final RecipeRepository recipeRepository;
    private final CategoryRepository categoryRepository;

    StatisticsFacade(RecipeRepository recipeRepository,CategoryRepository categoryRepository ) {
        this.recipeMapper = RecipeMapper.INSTANCE;
        this.recipeRepository = recipeRepository;
        this.categoryRepository = categoryRepository;
    }

    public List<StatisticsListModel> getRecipeCountByCategory() {
        Map<String, Integer> categoryCount = new HashMap<>();
        var recipes = recipeMapper.toDetailModelList(null);//recipeRepository.getAll());

        List<CategoryCountModel> categoryCounts = countRecipesPerCategory(recipes);
        int totalRecipes = recipes.size();
        List<StatisticsListModel> categoryStats = new ArrayList<>();

        // Create statistics models for each category
        for (CategoryCountModel categoryCount : categoryCounts) {
            int categoryId = categoryCount.categoryId();
            int count = categoryCount.count();
            double percentage = totalRecipes > 0 ? ((double) count / totalRecipes) * 100 : 0.0;

            // Fetch category color from the CategoryRepository using the category ID
            var category = categoryRepository.getById(categoryId);
            String categoryColor = category.getColor();
            String categoryName = category.getName();

            categoryStats.add(new StatisticsListModel(categoryName, categoryColor, count, percentage));
        }

        return categoryStats;
    }

    private List<CategoryCountModel> countRecipesPerCategory(List<RecipeDetailModel> recipes) {
        Map<Integer, CategoryCountModel> categoryCountMap = new HashMap<>();

        for (RecipeDetailModel recipe : recipes) {
            int categoryId = recipe.category().id();
            categoryCountMap.merge(categoryId, new CategoryCountModel(categoryId), (existing, newCount) -> existing.incremented());
        }

        return new ArrayList<>(categoryCountMap.values());
    }

    public StatisticsDetailModel getStatisticsDetail() {
        List<StatisticsListModel> categoryStats = getRecipeCountByCategory();
        return new StatisticsDetailModel(categoryStats);
    }
}
