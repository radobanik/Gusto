package gusto.business.facades;

import com.github.sviperll.result4j.Result;
import gusto.business.facades.interfaces.IRecipeFacade;
import gusto.business.mappers.RecipeMapper;
import gusto.business.models.IngredientModel;
import gusto.business.models.RecipeDetailModel;
import gusto.business.models.RecipeFilterModel;
import gusto.business.models.RecipeListModel;
import gusto.common.utils.error_message_formatter.ErrorMessageFormatter;
import gusto.common.utils.logger.interfaces.Logger;
import gusto.persistence.entities.*;
import gusto.persistence.repository.interfaces.*;
import gusto.persistence.unit_of_work.exceptions.UnitOfWorkException;
import gusto.persistence.unit_of_work.factories.interfaces.UnitOfWorkFactory;
import gusto.persistence.unit_of_work.interfaces.UnitOfWork;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class RecipeFacade extends FacadeBase implements IRecipeFacade {

    private final RecipeMapper recipeMapper;

    @Autowired
    public RecipeFacade(UnitOfWorkFactory unitOfWorkFactory, Logger logger) {
        super(unitOfWorkFactory, logger);
        recipeMapper = RecipeMapper.INSTANCE;
    }

    @Override
    public Result<Void, String> delete(int id) {
        final var userErrorMessage = "Error deleting Recipe";

        try (var unitOfWork = unitOfWorkFactory.Create()) {
            var recipeIngredientRepository = unitOfWork.getRepository(RecipeIngredientRepository.class);
            var recipeIngredientDeleteResult = recipeIngredientRepository.deleteByRecipeId(id);
            if (!(recipeIngredientDeleteResult instanceof Result.Success<Void, String>)) {
                return logAndReturnError(
                        ErrorMessageFormatter.formatError(String.format("Error deleting RecipeIngredients by Recipe ID %d: %s", id, ((Result.Error<Void, String>) recipeIngredientDeleteResult).error())),
                        userErrorMessage);
            }

            var recipeRepository = unitOfWork.getRepository(RecipeRepository.class);
            var recipeDeleteResult = recipeRepository.delete(id);
            if (!(recipeDeleteResult instanceof Result.Success<Void, String>)) {
                return logAndReturnError(
                        ErrorMessageFormatter.formatError(String.format("Error deleting Recipe with ID %d: %s", id, ((Result.Error<Void, String>) recipeDeleteResult).error())),
                        userErrorMessage);
            }
            unitOfWork.commit();
            return new Result.Success<>(null);
        } catch (UnitOfWorkException e) {
            return logAndReturnError(
                    ErrorMessageFormatter.formatError(String.format("Error creating UnitOfWork: %s", e.getMessage())),
                    userErrorMessage);
        } catch (Exception e) {
            return logAndReturnError(
                    ErrorMessageFormatter.formatError(String.format("Error deleting Recipe with ID %d: %s", id, e.getMessage())),
                    userErrorMessage);
        }
    }

    @Override
    public Result<RecipeDetailModel, String> get(int id) {
        final var userErrorMessage = "Error getting Recipe";

        try (var unitOfWork = unitOfWorkFactory.Create()) {
            var recipeRepository = unitOfWork.getRepository(RecipeRepository.class);
            var recipeEntityResult = recipeRepository.getById(id);
            if (!(recipeEntityResult instanceof Result.Success<RecipeEntity, String> success)) {
                return logAndReturnError(
                        ErrorMessageFormatter.formatError(String.format("Error retrieving Recipe with ID %d: %s", id, ((Result.Error<RecipeEntity, String>) recipeEntityResult).error())),
                        userErrorMessage
                );
            }

            var filledRecipeEntityResult = fillRecipeEntityWithAllData(unitOfWork, success.result());

            if (!(filledRecipeEntityResult instanceof Result.Success<RecipeEntity, String> filledRecipeEntity)) {
                return logAndReturnError(
                        ErrorMessageFormatter.formatError(String.format("Error retrieving filled Recipe with ID %d: %s", id, ((Result.Error<RecipeEntity, String>) filledRecipeEntityResult).error())),
                        userErrorMessage
                );
            }

            return new Result.Success<>(recipeMapper.toDetailModel(filledRecipeEntity.result()));
        } catch (UnitOfWorkException e) {
            return logAndReturnError(
                    ErrorMessageFormatter.formatError(String.format("Error creating UnitOfWork: %s", e.getMessage())),
                    userErrorMessage
            );
        } catch (Exception e) {
            return logAndReturnError(
                    ErrorMessageFormatter.formatError(String.format("Error getting Recipe with ID %d: %s", id, e.getMessage())),
                    userErrorMessage
            );
        }
    }

    @Override
    public Result<RecipeDetailModel, String> getByName(String name) {
        final var userErrorMessage = "Error getting Recipe by name";

        try (var unitOfWork = unitOfWorkFactory.Create()) {
            var recipeRepository = unitOfWork.getRepository(RecipeRepository.class);
            var recipeEntityResult = recipeRepository.getByName(name);

            if (!(recipeEntityResult instanceof Result.Success<RecipeEntity, String> success)) {
                return logAndReturnError(
                        ErrorMessageFormatter.formatError(
                                String.format("Error retrieving Recipe with name '%s': %s",
                                        name, ((Result.Error<RecipeEntity, String>) recipeEntityResult).error())
                        ),
                        userErrorMessage
                );
            }

            var filledRecipeEntityResult = fillRecipeEntityWithAllData(unitOfWork, success.result());

            if (!(filledRecipeEntityResult instanceof Result.Success<RecipeEntity, String> filledRecipeEntity)) {
                return logAndReturnError(
                        ErrorMessageFormatter.formatError(
                                String.format("Error retrieving filled Recipe with name '%s': %s",
                                        name, ((Result.Error<RecipeEntity, String>) filledRecipeEntityResult).error())
                        ),
                        userErrorMessage
                );
            }

            return new Result.Success<>(recipeMapper.toDetailModel(filledRecipeEntity.result()));
        } catch (UnitOfWorkException e) {
            return logAndReturnError(
                    ErrorMessageFormatter.formatError(
                            String.format("Error creating UnitOfWork: %s", e.getMessage())
                    ),
                    userErrorMessage
            );
        } catch (Exception e) {
            return logAndReturnError(
                    ErrorMessageFormatter.formatError(
                            String.format("Error getting Recipe with name '%s': %s",
                                    name, e.getMessage())
                    ),
                    userErrorMessage
            );
        }
    }

    @Override
    public Result<List<RecipeListModel>, String> getAll() {
        final var userErrorMessage = "Error getting Recipes";

        try (var unitOfWork = unitOfWorkFactory.Create()) {
            var recipeRepository = unitOfWork.getRepository(RecipeRepository.class);
            var recipeEntityResult = recipeRepository.getAll();
            if (!(recipeEntityResult instanceof Result.Success<List<RecipeEntity>, String> result)) {
                return logAndReturnError(
                        ErrorMessageFormatter.formatError(String.format("Error retrieving Recipe list: %s", ((Result.Error<List<RecipeEntity>, String>) recipeEntityResult).error())),
                        userErrorMessage
                );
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
        } catch (UnitOfWorkException e) {
            return logAndReturnError(
                    ErrorMessageFormatter.formatError(String.format("Error creating UnitOfWork: %s", e.getMessage())),
                    userErrorMessage
            );
        } catch (Exception e) {
            return logAndReturnError(
                    ErrorMessageFormatter.formatError(String.format("Error retrieving Recipe list: %s", e.getMessage())),
                    userErrorMessage
            );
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

            if (!(saveResult instanceof Result.Success<RecipeEntity, String> result)) {
                return logAndReturnErrors(
                        ErrorMessageFormatter.formatError(String.format("Error saving Recipe: %s", ((Result.Error<RecipeEntity, String>) saveResult).error())),
                        userErrorMessage
                );
            }

            var filledRecipeEntityResult = fillRecipeEntityWithAllData(unitOfWork, result.result());
            if (!(filledRecipeEntityResult instanceof Result.Success<RecipeEntity, String> filledRecipeEntity)) {
                return logAndReturnErrors(
                        ErrorMessageFormatter.formatError(String.format("Error retrieving filled Recipe with ID %d: %s", result.result().id(), ((Result.Error<RecipeEntity, String>) filledRecipeEntityResult).error())),
                        userErrorMessage
                );
            }

            unitOfWork.commit();
            return new Result.Success<>(recipeMapper.toDetailModel(filledRecipeEntity.result()));
        } catch (UnitOfWorkException e) {
            return logAndReturnErrors(
                    ErrorMessageFormatter.formatError(String.format("Error creating UnitOfWork: %s", e.getMessage())),
                    userErrorMessage
            );
        } catch (Exception e) {
            return logAndReturnErrors(
                    ErrorMessageFormatter.formatError(String.format("Error saving Recipe: %s", e.getMessage())),
                    userErrorMessage
            );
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

            if (!(getByIdResult instanceof Result.Success<RecipeEntity, String>)) {
                return logAndReturnErrors(
                        ErrorMessageFormatter.formatError(String.format("Error retrieving Recipe with ID %d: %s", model.id(), ((Result.Error<RecipeEntity, String>) getByIdResult).error())),
                        userErrorMessage
                );
            }

            var updateResult = recipeRepository.update(recipeMapper.toEntity(model));
            if (!(updateResult instanceof Result.Success<RecipeEntity, String> updateResultInstance)) {
                return logAndReturnErrors(
                        ErrorMessageFormatter.formatError(String.format("Error updating Recipe: %s", ((Result.Error<RecipeEntity, String>) updateResult).error())),
                        userErrorMessage
                );
            }

            var filledRecipeEntityResult = fillRecipeEntityWithAllData(unitOfWork, updateResultInstance.result());

            if (!(filledRecipeEntityResult instanceof Result.Success<RecipeEntity, String> filledRecipeEntity)) {
                return logAndReturnErrors(
                        ErrorMessageFormatter.formatError(String.format("Error retrieving filled Recipe with ID %d: %s", updateResultInstance.result().id(), ((Result.Error<RecipeEntity, String>) filledRecipeEntityResult).error())),
                        userErrorMessage
                );
            }

            unitOfWork.commit();
            return new Result.Success<>(recipeMapper.toDetailModel(filledRecipeEntity.result()));

        } catch (UnitOfWorkException e) {
            return logAndReturnErrors(
                    ErrorMessageFormatter.formatError(String.format("Error creating UnitOfWork: %s", e.getMessage())),
                    userErrorMessage
            );
        } catch (Exception e) {
            return logAndReturnErrors(
                    ErrorMessageFormatter.formatError(String.format("Error updating Recipe: %s", e.getMessage())),
                    userErrorMessage
            );
        }
    }

    public  Result<List<RecipeDetailModel>, String> getFiltered(RecipeFilterModel filter) {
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

        recipes = recipes.stream()
                .filter(r -> r.recipeIngredients().stream()
                                .map(i -> i.ingredient().name())
                                .collect(Collectors.toSet())
                                .containsAll(filter.ingredients().stream()
                                        .map(IngredientModel::name)
                                        .collect(Collectors.toSet())
                        )
                )
                .collect(Collectors.toList());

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
        Result<Map<Integer, CategoryEntity>, String> recipeCategoriesResult = categoryRepository.getCategoriesByRecipeIds(recipeIds);

        if (!(recipeCategoriesResult instanceof Result.Success<Map<Integer, CategoryEntity>, String> recipeCategories)) {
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
        if (!(recipeCategoryResult instanceof Result.Success<CategoryEntity, String> categorySuccessResult)) {
            return logAndReturnError(
                    ErrorMessageFormatter.formatError(String.format("Error retrieving Category of Recipe with ID %d: %s", categoryEntityId, ((Result.Error<CategoryEntity, String>) recipeCategoryResult).error())),
                    userErrorMessage
            );
        }
        return categorySuccessResult;
    }

    private Result<List<RecipeIngredientEntity>, String> getRecipeIngredientsOfRecipe(UnitOfWork unitOfWork, RecipeEntity recipeEntity) {
        final var userErrorMessage = "Error getting Recipe";

        var recipeIngredientRepository = unitOfWork.getRepository(RecipeIngredientRepository.class);
        var recipeIngredientResult = recipeIngredientRepository.getByRecipeId(recipeEntity.id());

        if (!(recipeIngredientResult instanceof Result.Success<List<RecipeIngredientEntity>, String> recipeIngredientSuccessResult)) {
            return logAndReturnError(
                    ErrorMessageFormatter.formatError(String.format("Error retrieving RecipeIngredients of Recipe with ID %d: %s", recipeEntity.id(), ((Result.Error<List<RecipeIngredientEntity>, String>) recipeIngredientResult).error())),
                    userErrorMessage
            );
        }

        var ingredientRepository = unitOfWork.getRepository(IngredientRepository.class);
        var unitRepository = unitOfWork.getRepository(UnitRepository.class);

        List<RecipeIngredientEntity> filledRecipeIngredients = new ArrayList<>();

        for (var recipeIngredient : ((Result.Success<List<RecipeIngredientEntity>, String>) recipeIngredientResult).result()) {
            var ingredient = ingredientRepository.getById(recipeIngredient.ingredientId()) instanceof Result.Success<IngredientEntity, String> success
                    ? success.result()
                    : null;

            var unit = unitRepository.getById(recipeIngredient.unitId()) instanceof Result.Success<UnitEntity, String> success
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

        if (recipeFetchByNameResult instanceof Result.Success<RecipeEntity, String> recipeWithIdenticalNameExists) {
            final var userErrorMessage = String.format("Recipe with name %s exists", recipeName);

            if (recipeWithIdenticalNameExists.result().id() != recipeId) {
                return logAndReturnError(
                        ErrorMessageFormatter.formatError(String.format("Recipe with name %s exists", recipeName)),
                        userErrorMessage);
            }
        }

        return Result.success(null);
    }
}
