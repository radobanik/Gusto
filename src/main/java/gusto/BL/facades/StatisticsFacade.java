package gusto.BL.facades;

import com.github.sviperll.result4j.Result;
import gusto.BL.facades.interfaces.IStatisticsFacade;
import gusto.BL.mappers.CategoryMapper;
import gusto.BL.mappers.RecipeMapper;
import gusto.BL.models.*;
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
    private final UnitOfWorkFactory unitOfWorkFactory;

    @Autowired
    public StatisticsFacade(UnitOfWorkFactory unitOfWorkFactory, Logger logger) {
        super(logger);
        this.recipeMapper = RecipeMapper.INSTANCE;
        this.categoryMapper = CategoryMapper.INSTANCE;
        this.unitOfWorkFactory = unitOfWorkFactory;
    }

    public List<StatisticsListModel> getRecipeCountByCategory() {
        try (var unitOfWork = unitOfWorkFactory.Create()) {
            var recipeRepository = unitOfWork.getRepository(RecipeRepository.class);
            var categoryRepository = unitOfWork.getRepository(CategoryRepository.class);

            Result<List<RecipeEntity>, String> recipeEntityResult = recipeRepository.getAll();
            if (!(recipeEntityResult instanceof Result.Success<List<RecipeEntity>, String> success)) {
                logger.logError(ErrorMessageFormatter.formatError("Error fetching recipes"));
                return new ArrayList<>();
            }

            List<RecipeListModel> recipes = recipeMapper.toListModelList(success.result());
            List<CategoryCountModel> categoryCounts = countRecipesPerCategory(recipes);
            int totalRecipes = recipes.size();
            List<StatisticsListModel> categoryStats = new ArrayList<>();

            for (CategoryCountModel categoryCount : categoryCounts) {
                int categoryId = categoryCount.categoryId();
                Result<CategoryEntity, String> categoryEntityResult = categoryRepository.getById(categoryId);

                if (!(categoryEntityResult instanceof Result.Success<CategoryEntity, String> catSuccess)) {
                    logger.logError(ErrorMessageFormatter.formatError("Error fetching category with ID " + categoryId));
                    continue;
                }

                CategoryModel category = categoryMapper.toModel(catSuccess.result());
                int count = categoryCount.count();
                double percentage = totalRecipes > 0 ? ((double) count / totalRecipes) * 100 : 0.0;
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
