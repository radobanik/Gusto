package gusto.business.facades;

import com.github.sviperll.result4j.Result;
import gusto.business.facades.interfaces.IStatisticsFacade;
import gusto.business.mappers.RecipeMapper;
import gusto.business.models.RecipeListModel;
import gusto.business.models.StatisticsDetailModel;
import gusto.business.models.StatisticsListModel;
import gusto.common.utils.error_message_formatter.ErrorMessageFormatter;
import gusto.common.utils.logger.interfaces.Logger;
import gusto.persistence.entities.CategoryEntity;
import gusto.persistence.entities.RecipeEntity;
import gusto.persistence.repository.interfaces.CategoryRepository;
import gusto.persistence.repository.interfaces.RecipeRepository;
import gusto.persistence.unit_of_work.exceptions.UnitOfWorkException;
import gusto.persistence.unit_of_work.factories.interfaces.UnitOfWorkFactory;
import gusto.persistence.unit_of_work.interfaces.UnitOfWork;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class StatisticsFacade extends FacadeBase implements IStatisticsFacade {

    private final RecipeMapper recipeMapper;

    @Autowired
    public StatisticsFacade(UnitOfWorkFactory unitOfWorkFactory, Logger logger) {
        super(unitOfWorkFactory, logger);
        this.recipeMapper = RecipeMapper.INSTANCE;
    }

    @Override
    public List<StatisticsListModel> getRecipeCountByCategory() {
        try (var unitOfWork = unitOfWorkFactory.Create()) {
            var recipeRepository = unitOfWork.getRepository(RecipeRepository.class);
            var categoryRepository = unitOfWork.getRepository(CategoryRepository.class);

            var recipeEntities = fetchRecipes(recipeRepository);
            if (recipeEntities.isEmpty()) {
                return new ArrayList<>();
            }

            var filledRecipes = fillRecipeEntityCategoriesList(unitOfWork, recipeEntities);
            var recipes = recipeMapper.toListModelList(filledRecipes);
            var categoryCounts = countRecipesPerCategory(recipes);

            return generateCategoryStats(categoryRepository, categoryCounts, recipes.size());
        } catch (UnitOfWorkException e) {
            logger.logError(ErrorMessageFormatter.formatError("Error creating UnitOfWork: " + e.getMessage()));
        } catch (Exception e) {
            logger.logError(ErrorMessageFormatter.formatError("Unexpected error in getRecipeCountByCategory: " + e.getMessage()));
        }
        return new ArrayList<>();
    }

    @Override
    public StatisticsDetailModel getStatisticsDetail() {
        var categoryStats = getRecipeCountByCategory();
        return new StatisticsDetailModel(categoryStats);
    }

    private List<RecipeEntity> fetchRecipes(RecipeRepository recipeRepository) {
        var recipeEntityResult = recipeRepository.getAll();
        if (recipeEntityResult instanceof Result.Success<List<RecipeEntity>, String> success) {
            return success.result();
        }
        logger.logError(ErrorMessageFormatter.formatError("Error fetching recipes"));
        return new ArrayList<>();
    }

    private List<StatisticsListModel> generateCategoryStats(CategoryRepository categoryRepository, Map<Integer, Integer> categoryCounts, int totalRecipes) {
        List<StatisticsListModel> categoryStats = new ArrayList<>();
        for (var entry : categoryCounts.entrySet()) {
            var categoryId = entry.getKey();
            var count = entry.getValue();
            var category = fetchCategory(categoryRepository, categoryId);
            if (category != null) {
                var percentage = calculatePercentage(count, totalRecipes);
                categoryStats.add(new StatisticsListModel(category.name(), category.color(), count, percentage));
            }
        }
        return categoryStats;
    }

    private CategoryEntity fetchCategory(CategoryRepository categoryRepository, Integer categoryId) {
        var categoryEntityResult = categoryRepository.getById(categoryId);
        if (categoryEntityResult instanceof Result.Success<CategoryEntity, String> catSuccess) {
            return catSuccess.result();
        }
        logger.logError(ErrorMessageFormatter.formatError("Error fetching category with ID " + categoryId));
        return null;
    }

    private double calculatePercentage(int count, int totalRecipes) {
        return totalRecipes > 0 ? ((double) count / totalRecipes) * 100 : 0.0;
    }

    private Map<Integer, Integer> countRecipesPerCategory(List<RecipeListModel> recipes) {
        Map<Integer, Integer> categoryCountMap = new HashMap<>();
        recipes.forEach(recipe -> categoryCountMap.merge(recipe.category().id(), 1, Integer::sum));
        return categoryCountMap;
    }

    private List<RecipeEntity> fillRecipeEntityCategoriesList(UnitOfWork unitOfWork, List<RecipeEntity> recipeEntities) {
        List<Integer> recipeIds = recipeEntities.stream().map(RecipeEntity::id).toList();
        var categoryRepository = unitOfWork.getRepository(CategoryRepository.class);
        Result<Map<Integer, CategoryEntity>, String> recipeCategoriesResult = categoryRepository.getCategoriesByRecipeIds(recipeIds);

        if (!(recipeCategoriesResult instanceof Result.Success<Map<Integer, CategoryEntity>, String> recipeCategories)) {
            return recipeEntities;
        }

        Map<Integer, CategoryEntity> recipeCategoryMap = recipeCategories.result();
        return recipeEntities.stream()
                .map(recipe -> updateRecipeWithCategory(recipe, recipeCategoryMap))
                .toList();
    }

    private RecipeEntity updateRecipeWithCategory(RecipeEntity recipe, Map<Integer, CategoryEntity> recipeCategoryMap) {
        CategoryEntity category = recipeCategoryMap.get(recipe.id());
        return category != null
                ? new RecipeEntity(recipe.id(), recipe.name(), recipe.description(), recipe.recipeIngredients(),
                category, recipe.categoryId(), recipe.instructions(), recipe.portions(),
                recipe.preparationTime(), recipe.lastChange())
                : recipe;
    }
}
