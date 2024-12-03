package gusto.business.facades;

import com.github.sviperll.result4j.Result;
import gusto.business.mappers.RecipeMapper;
import gusto.business.models.*;
import gusto.common.utils.Error;
import gusto.common.utils.logger.interfaces.Logger;
import gusto.persistence.entities.*;
import gusto.persistence.repository.interfaces.*;
import gusto.persistence.unitofwork.factories.interfaces.UnitOfWorkFactory;
import gusto.persistence.unitofwork.interfaces.UnitOfWork;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class RecipeFacadeImpl extends FacadeBaseImpl implements gusto.business.facades.interfaces.RecipeFacade {

    private final RecipeMapper recipeMapper;

    @Autowired
    public RecipeFacadeImpl(UnitOfWorkFactory unitOfWorkFactory, Logger logger) {
        super(unitOfWorkFactory, logger);
        recipeMapper = RecipeMapper.INSTANCE;
    }

    @Override
    public Result<Void, String> delete(int id) {
        final var userErrorMessage = "Error deleting Recipe";

        try (var unitOfWork = unitOfWorkFactory.Create()) {
            var recipeIngredientRepository = unitOfWork.getRepository(RecipeIngredientRepository.class);
            var recipeIngredientDeleteResult = recipeIngredientRepository.deleteByRecipeId(id);
            if (!(recipeIngredientDeleteResult instanceof Result.Success<Void, Error>)) {
                return new Result.Error<>(userErrorMessage);
            }

            var recipeRepository = unitOfWork.getRepository(RecipeRepository.class);
            var recipeDeleteResult = recipeRepository.delete(id);
            if (!(recipeDeleteResult instanceof Result.Success<Void, Error>)) {
                return new Result.Error<>(userErrorMessage);
            }
            unitOfWork.commit();
            return new Result.Success<>(null);
        } catch (Exception e) {
            return logAndReturnError(
                    new Error(e),
                    userErrorMessage);
        }
    }

    @Override
    public Result<RecipeDetailModel, String> get(int id) {
        final var userErrorMessage = "Error getting Recipe";

        try (var unitOfWork = unitOfWorkFactory.Create()) {
            var recipeRepository = unitOfWork.getRepository(RecipeRepository.class);
            var recipeEntityResult = recipeRepository.getById(id);
            if (!(recipeEntityResult instanceof Result.Success<RecipeEntity, Error> success)) {
                return new Result.Error<>(userErrorMessage);
            }

            var filledRecipeEntityResult = fillRecipeEntityWithAllData(unitOfWork, success.result());

            if (!(filledRecipeEntityResult instanceof Result.Success<RecipeEntity, String> filledRecipeEntity)) {
                return new Result.Error<>(userErrorMessage);
            }

            return new Result.Success<>(recipeMapper.toDetailModel(filledRecipeEntity.result()));
        } catch (Exception e) {
            return logAndReturnError(
                    new Error(e),
                    userErrorMessage);
        }
    }

    @Override
    public Result<RecipeDetailModel, String> getByName(String name) {
        final var userErrorMessage = "Error getting Recipe by name";

        try (var unitOfWork = unitOfWorkFactory.Create()) {
            var recipeRepository = unitOfWork.getRepository(RecipeRepository.class);
            var recipeEntityResult = recipeRepository.getByName(name);

            if (!(recipeEntityResult instanceof Result.Success<RecipeEntity, Error> success)) {
                return new Result.Error<>(userErrorMessage);
            }

            var filledRecipeEntityResult = fillRecipeEntityWithAllData(unitOfWork, success.result());

            if (!(filledRecipeEntityResult instanceof Result.Success<RecipeEntity, String> filledRecipeEntity)) {
                return new Result.Error<>(userErrorMessage);
            }

            return new Result.Success<>(recipeMapper.toDetailModel(filledRecipeEntity.result()));
        } catch (Exception e) {
            return logAndReturnError(
                    new Error(e),
                    userErrorMessage);
        }
    }

    @Override
    public Result<List<RecipeListModel>, String> getAll() {
        final var userErrorMessage = "Error getting Recipes";

        try (var unitOfWork = unitOfWorkFactory.Create()) {
            var recipeRepository = unitOfWork.getRepository(RecipeRepository.class);
            var recipeEntityResult = recipeRepository.getAll();
            if (!(recipeEntityResult instanceof Result.Success<List<RecipeEntity>, Error> result)) {
                return new Result.Error<>(userErrorMessage);
            }

            List<RecipeEntity> filled = new ArrayList<>();

            for (var r : result.result()) {
                var fill = fillRecipeEntityWithAllData(unitOfWork, r) instanceof Result.Success<RecipeEntity, String> success
                        ? success.result()
                        : null;

                if (fill != null)
                    filled.add(fill);
            }

            return new Result.Success<>(recipeMapper.toListModelList(filled));
        } catch (Exception e) {
            return logAndReturnError(
                    new Error(e),
                    userErrorMessage);
        }
    }

    @Override
    public Result<RecipeDetailModel, List<String>> save(RecipeDetailModel model) {
        var validationResult = validate(model);

        if (validationResult instanceof Result.Error<Boolean, List<String>> error) {
            return new Result.Error<>(error.error());
        }

        var userErrorMessage = String.format("Error saving Recipe: %s", model.name());

        try (var unitOfWork = unitOfWorkFactory.Create()) {
            var recipeRepository = unitOfWork.getRepository(RecipeRepository.class);

            var guardIfRecipeNameAlreadyUsedResult = guardIfRecipeNameAlreadyUsed(recipeRepository, model.name(), model.id());

            if (!(guardIfRecipeNameAlreadyUsedResult instanceof Result.Success<Void, String>)) {
                return new Result.Error<>(List.of(((Result.Error<Void, String>) guardIfRecipeNameAlreadyUsedResult).error()));
            }

            var recipeEntity = recipeMapper.toEntity(model);
            var saveResult = recipeRepository.add(recipeEntity);

            if (!(saveResult instanceof Result.Success<RecipeEntity, Error> result)) {
                return new Result.Error<>(List.of(userErrorMessage));
            }

            var filledRecipeEntityResult = fillRecipeEntityWithAllData(unitOfWork, result.result());
            if (!(filledRecipeEntityResult instanceof Result.Success<RecipeEntity, String> filledRecipeEntity)) {
                return new Result.Error<>(List.of(userErrorMessage));
            }

            unitOfWork.commit();
            return new Result.Success<>(recipeMapper.toDetailModel(filledRecipeEntity.result()));
        } catch (Exception e) {
            return logAndReturnErrors(
                    new Error(e),
                    userErrorMessage);
        }
    }

    @Override
    public Result<RecipeDetailModel, List<String>> update(RecipeDetailModel model) {
        var validationResult = validate(model);

        if (validationResult instanceof Result.Error<Boolean, List<String>> error) {
            return new Result.Error<>(error.error());
        }

        var userErrorMessage = String.format("Error updating Recipe: %s", model.name());

        try (var unitOfWork = unitOfWorkFactory.Create()) {
            var recipeRepository = unitOfWork.getRepository(RecipeRepository.class);

            var guardIfRecipeNameAlreadyUsedResult = guardIfRecipeNameAlreadyUsed(recipeRepository, model.name(), model.id());

            if (!(guardIfRecipeNameAlreadyUsedResult instanceof Result.Success<Void, String>)) {
                return new Result.Error<>(List.of(((Result.Error<Void, String>) guardIfRecipeNameAlreadyUsedResult).error()));
            }

            var getByIdResult = recipeRepository.getById(model.id());

            if (!(getByIdResult instanceof Result.Success<RecipeEntity, Error>)) {
                return new Result.Error<>(List.of(userErrorMessage));
            }

            var updateResult = recipeRepository.update(recipeMapper.toEntity(model));
            if (!(updateResult instanceof Result.Success<RecipeEntity, Error> updateResultInstance)) {
                return new Result.Error<>(List.of(userErrorMessage));
            }

            var filledRecipeEntityResult = fillRecipeEntityWithAllData(unitOfWork, updateResultInstance.result());

            if (!(filledRecipeEntityResult instanceof Result.Success<RecipeEntity, String> filledRecipeEntity)) {
                return new Result.Error<>(List.of(userErrorMessage));
            }

            unitOfWork.commit();
            return new Result.Success<>(recipeMapper.toDetailModel(filledRecipeEntity.result()));

        } catch (Exception e) {
            return logAndReturnErrors(
                    new Error(e),
                    userErrorMessage);
        }
    }

    @Override
    public Result<Double, String> getOverallNutritionValue(int id) {
        final String userErrorMessage = "Error getting Recipe";

        Result<RecipeDetailModel, String> recipeGetResult = get(id);
        if (recipeGetResult instanceof Result.Success<RecipeDetailModel, String> success) {
            RecipeDetailModel recipe = success.result();
            return new Result.Success<>(getOverallNutritionValue(recipe.recipeIngredients()));
        }

        return new Result.Error<>(userErrorMessage);
    }

    public static Double getOverallNutritionValue(List<RecipeIngredientModel> ingredients) {
        double total = 0;
        for (RecipeIngredientModel ing : ingredients) {
            total += ing.quantity() * ing.unit().quantityBaseUnit() * ing.ingredient().kcal();
        }

        return total;
    }

    public Result<List<RecipeDetailModel>, String> getFiltered(RecipeFilterModel filter) {
        List<RecipeDetailModel> recipes = getAll() instanceof Result.Success<List<RecipeListModel>, String> success
                ? success.result().stream()
                .map(x -> get(x.id()) instanceof Result.Success<RecipeDetailModel, String> detailSuccess
                        ? detailSuccess.result()
                        : null)
                .toList()
                : List.of();


        if (filter.recipe_category() != null) {
            recipes = recipes.stream()
                    .filter(r -> r.category().id() == filter.recipe_category().id())
                    .toList();
        }

        if (filter.portionsFrom().isPresent()) {
            recipes = recipes.stream()
                    .filter(r -> r.portions() >= filter.portionsFrom().get())
                    .collect(Collectors.toList());
        }

        if (filter.portionsTo().isPresent()) {
            recipes = recipes.stream()
                    .filter(r -> r.portions() <= filter.portionsTo().get())
                    .collect(Collectors.toList());
        }

        if (filter.preparationTimeFrom().isPresent()) {
            recipes = recipes.stream()
                    .filter(r -> r.preparationTime() >= filter.preparationTimeFrom().get())
                    .collect(Collectors.toList());
        }

        if (filter.preparationTimeTo().isPresent()) {
            recipes = recipes.stream()
                    .filter(r -> r.preparationTime() <= filter.preparationTimeTo().get())
                    .collect(Collectors.toList());
        }

        Set<String> filterIngredientNames = filter.ingredients().stream()
                .map(IngredientModel::name)
                .collect(Collectors.toSet());

        if (!filterIngredientNames.isEmpty()) {

                recipes = recipes.stream()
                        .filter(r -> {
                            Set<String> recipeIngredientNames = r.recipeIngredients().stream()
                                .map(i -> i.ingredient().name())
                                .collect(Collectors.toSet());
                return recipeIngredientNames.stream().anyMatch(filterIngredientNames::contains);
            })
                        .collect(Collectors.toList());

        }
        return new Result.Success<>(recipes);
    }

    private Result<RecipeEntity, String> fillRecipeEntityWithAllData(UnitOfWork unitOfWork, RecipeEntity recipeEntity) {
        return new Result.Success<>(new RecipeEntity(recipeEntity.id(),
                recipeEntity.name(),
                recipeEntity.description(),
                (getRecipeIngredientsOfRecipe(unitOfWork, recipeEntity) instanceof Result.Success<List<RecipeIngredientEntity>, String> recipeIngredientResult)
                        ? recipeIngredientResult.result()
                        : new ArrayList<>(),
                (getCategoryOfRecipe(unitOfWork, recipeEntity.categoryId()) instanceof Result.Success<CategoryEntity, String> categorySuccessResult)
                        ? categorySuccessResult.result()
                        : null,
                recipeEntity.categoryId(),
                recipeEntity.instructions(),
                recipeEntity.portions(),
                recipeEntity.preparationTime(),
                recipeEntity.lastChange())
        );
    }

    private List<RecipeEntity> fillRecipeEntityCategoriesList(UnitOfWork unitOfWork, List<RecipeEntity> recipeEntities) {
        List<Integer> recipeIds = recipeEntities.stream().map(RecipeEntity::id).toList();

        var categoryRepository = unitOfWork.getRepository(CategoryRepository.class);
        var recipeCategoriesResult = categoryRepository.getCategoriesByRecipeIds(recipeIds);

        if (!(recipeCategoriesResult instanceof Result.Success<Map<Integer, CategoryEntity>, Error> recipeCategories)) {
            return recipeEntities;
        }

        Map<Integer, CategoryEntity> recipeCategoryMap = recipeCategories.result();

        return recipeEntities.stream()
                .map(recipe -> {
                    CategoryEntity category = recipeCategoryMap.get(recipe.id());
                    return category != null
                            ? new RecipeEntity(recipe.id(),
                            recipe.name(),
                            recipe.description(),
                            recipe.recipeIngredients(),
                            category,
                            recipe.categoryId(),
                            recipe.instructions(),
                            recipe.portions(),
                            recipe.preparationTime(),
                            recipe.lastChange())
                            : recipe;
                })
                .toList();
    }

    private Result<CategoryEntity, String> getCategoryOfRecipe(UnitOfWork unitOfWork, int categoryEntityId) {
        final var userErrorMessage = "Error getting Recipe";
        var categoryRepository = unitOfWork.getRepository(CategoryRepository.class);
        var recipeCategoryResult = categoryRepository.getById(categoryEntityId);
        if (!(recipeCategoryResult instanceof Result.Success<CategoryEntity, Error> categorySuccessResult)) {
            return logAndReturnError(
                    ((Result.Error<CategoryEntity, Error>) recipeCategoryResult).error(),
                    userErrorMessage
            );
        }
        return Result.success(categorySuccessResult.result());
    }

    private Result<List<RecipeIngredientEntity>, String> getRecipeIngredientsOfRecipe(UnitOfWork unitOfWork, RecipeEntity recipeEntity) {
        final var userErrorMessage = "Error getting Recipe";

        var recipeIngredientRepository = unitOfWork.getRepository(RecipeIngredientRepository.class);
        var recipeIngredientResult = recipeIngredientRepository.getByRecipeId(recipeEntity.id());

        if (!(recipeIngredientResult instanceof Result.Success<List<RecipeIngredientEntity>, Error> recipeIngredientSuccessResult)) {
            return new Result.Error<>(userErrorMessage);
        }

        var ingredientRepository = unitOfWork.getRepository(IngredientRepository.class);
        var unitRepository = unitOfWork.getRepository(UnitRepository.class);

        List<RecipeIngredientEntity> filledRecipeIngredients = new ArrayList<>();

        for (var recipeIngredient : recipeIngredientSuccessResult.result()) {
            var ingredient = ingredientRepository.getById(recipeIngredient.ingredientId()) instanceof Result.Success<IngredientEntity, Error> success
                    ? success.result()
                    : null;

            var unit = unitRepository.getById(recipeIngredient.unitId()) instanceof Result.Success<UnitEntity, Error> success
                    ? success.result()
                    : null;

            filledRecipeIngredients.add(
                    new RecipeIngredientEntity(
                            recipeIngredient.id(),
                            ingredient,
                            ingredient.id(),
                            recipeEntity,
                            recipeEntity.id(),
                            recipeIngredient.quantity(),
                            unit,
                            unit.id()
                    )
            );
        }

        return new Result.Success<>(filledRecipeIngredients);
    }

    private Result<Void, String> guardIfRecipeNameAlreadyUsed(RecipeRepository recipeRepository, String recipeName, int recipeId) {
        var recipeFetchByNameResult = recipeRepository.getByName(recipeName);

        if (recipeFetchByNameResult instanceof Result.Success<RecipeEntity, Error> recipeWithIdenticalNameExists) {
            final var userErrorMessage = String.format("Recipe with name %s exists", recipeName);

            if (recipeWithIdenticalNameExists.result().id() != recipeId) {
                return new Result.Error<>(userErrorMessage);
            }
        }

        return Result.success(null);
    }
}
