package gusto.BL.facades;

import com.github.sviperll.result4j.Result;
import gusto.BL.facades.interfaces.IStatisticsFacade;
import gusto.BL.mappers.CategoryMapper;
import gusto.BL.mappers.RecipeMapper;
import gusto.BL.models.CategoryCountModel;
import gusto.BL.models.RecipeListModel;
import gusto.BL.models.StatisticsDetailModel;
import gusto.BL.models.StatisticsListModel;
import gusto.COMMON.utils.error_message_formatter.ErrorMessageFormatter;
import gusto.COMMON.utils.logger.interfaces.Logger;
import gusto.DAL.entities.CategoryEntity;
import gusto.DAL.entities.RecipeEntity;
import gusto.DAL.repository.interfaces.CategoryRepository;
import gusto.DAL.repository.interfaces.RecipeRepository;
import gusto.DAL.unit_of_work.exceptions.UnitOfWorkException;
import gusto.DAL.unit_of_work.factories.interfaces.UnitOfWorkFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class StatisticsFacade extends FacadeBase implements IStatisticsFacade {

    private final RecipeMapper recipeMapper;
    private final CategoryMapper categoryMapper;

    @Autowired
    public StatisticsFacade(UnitOfWorkFactory unitOfWorkFactory, Logger logger) {
        super(unitOfWorkFactory, logger);
        this.recipeMapper = RecipeMapper.INSTANCE;
        this.categoryMapper = CategoryMapper.INSTANCE;
    }

    public List<StatisticsListModel> getRecipeCountByCategory() {
        try (var unitOfWork = unitOfWorkFactory.Create()) {
            var recipeRepository = unitOfWork.getRepository(RecipeRepository.class);
            var categoryRepository = unitOfWork.getRepository(CategoryRepository.class);

            var recipeEntityResult = recipeRepository.getAll();
            if (!(recipeEntityResult instanceof Result.Success<List<RecipeEntity>, String> success)) {
                logger.logError(ErrorMessageFormatter.formatError("Error fetching recipes"));
                return new ArrayList<>();
            }

            var recipes = recipeMapper.toListModelList(success.result());
            var categoryCounts = countRecipesPerCategory(recipes);
            var totalRecipes = recipes.size();
            List<StatisticsListModel> categoryStats = new ArrayList<>();

            for (var categoryCount : categoryCounts) {
                var categoryId = categoryCount.categoryId();
                var categoryEntityResult = categoryRepository.getById(categoryId);

                if (!(categoryEntityResult instanceof Result.Success<CategoryEntity, String> catSuccess)) {
                    logger.logError(ErrorMessageFormatter.formatError("Error fetching category with ID " + categoryId));
                    continue;
                }

                var category = categoryMapper.toModel(catSuccess.result());
                var count = categoryCount.count();
                var percentage = totalRecipes > 0 ? ((double) count / totalRecipes) * 100 : 0.0;
                categoryStats.add(new StatisticsListModel(category.name(), category.color(), count, percentage));
            }

            return categoryStats;
        } catch (UnitOfWorkException e) {
            logger.logError(ErrorMessageFormatter.formatError("Error creating UnitOfWork: " + e.getMessage()));
        } catch (Exception e) {
            logger.logError(ErrorMessageFormatter.formatError("Unexpected error in getRecipeCountByCategory: " + e.getMessage()));
        }

        return new ArrayList<>();
    }

    private List<CategoryCountModel> countRecipesPerCategory(List<RecipeListModel> recipes) {
        Map<Integer, CategoryCountModel> categoryCountMap = new HashMap<>();

        for (var recipe : recipes) {
            var categoryId = recipe.category().id();
            categoryCountMap.merge(categoryId, new CategoryCountModel(categoryId), (existing, newCount) -> existing.incremented());
        }

        return new ArrayList<>(categoryCountMap.values());
    }

    public StatisticsDetailModel getStatisticsDetail() {
        var categoryStats = getRecipeCountByCategory();
        return new StatisticsDetailModel(categoryStats);
    }
}
