package gusto.BL.facades;

import com.github.sviperll.result4j.Result;
import gusto.BL.facades.interfaces.IStatisticsFacade;
import gusto.BL.mappers.CategoryMapper;
import gusto.BL.mappers.RecipeMapper;
import gusto.BL.models.*;
import gusto.COMMON.utils.error_message_formatter.ErrorMessageFormatter;
import gusto.DAL.entities.CategoryEntity;
import gusto.DAL.entities.RecipeEntity;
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
    private final CategoryMapper categoryMapper;

    StatisticsFacade(RecipeRepository recipeRepository,CategoryRepository categoryRepository ) {
        this.recipeMapper = RecipeMapper.INSTANCE;
        this.categoryMapper = CategoryMapper.INSTANCE;
        this.recipeRepository = recipeRepository;
        this.categoryRepository = categoryRepository;
    }

    public List<StatisticsListModel> getRecipeCountByCategory() {
        Result<List<RecipeEntity>, String> recipeEntityResult = recipeRepository.getAll();

        List<RecipeListModel> recipes = recipeEntityResult instanceof Result.Success<List<RecipeEntity>, String> success ? recipeMapper.toListModelList(success.result()) : new ArrayList<RecipeListModel>();

        List<CategoryCountModel> categoryCounts = countRecipesPerCategory(recipes);
        int totalRecipes = recipes.size();
        List<StatisticsListModel> categoryStats = new ArrayList<>();

        // Create statistics models for each category
        for (CategoryCountModel categoryCount : categoryCounts) {
            int categoryId = categoryCount.categoryId();
            int count = categoryCount.count();
            double percentage = totalRecipes > 0 ? ((double) count / totalRecipes) * 100 : 0.0;

            // Fetch category color from the CategoryRepository using the category ID
            Result<CategoryEntity, String> categoryEntityResult = categoryRepository.getById(categoryId);

            CategoryModel category;
            if (categoryEntityResult instanceof Result.Success<CategoryEntity, String> success) {
                category = categoryMapper.toModel(success.result());
            } else {
                continue;
            }

            String categoryColor = category.color();
            String categoryName = category.name();

            categoryStats.add(new StatisticsListModel(categoryName, categoryColor, count, percentage));
        }

        return categoryStats;
    }

    private List<CategoryCountModel> countRecipesPerCategory(List<RecipeListModel> recipes) {
        Map<Integer, CategoryCountModel> categoryCountMap = new HashMap<>();

        for (RecipeListModel recipe : recipes) {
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
