package gusto.business.facades;

import com.github.sviperll.result4j.Result;
import gusto.business.facades.interfaces.IIngredientFacade;
import gusto.business.mappers.IngredientMapper;
import gusto.business.models.IngredientModel;
import gusto.common.utils.error_message_formatter.ErrorMessageFormatter;
import gusto.common.utils.logger.interfaces.Logger;
import gusto.persistence.entities.IngredientEntity;
import gusto.persistence.entities.RecipeIngredientEntity;
import gusto.persistence.repository.interfaces.IngredientRepository;
import gusto.persistence.repository.interfaces.RecipeIngredientRepository;
import gusto.persistence.unit_of_work.exceptions.UnitOfWorkException;
import gusto.persistence.unit_of_work.factories.interfaces.UnitOfWorkFactory;
import gusto.persistence.unit_of_work.interfaces.UnitOfWork;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class IngredientFacade extends FacadeBase implements IIngredientFacade {

    private final IngredientMapper ingredientMapper;

    @Autowired
    public IngredientFacade(UnitOfWorkFactory unitOfWorkFactory, Logger logger) {
        super(unitOfWorkFactory, logger);
        ingredientMapper = IngredientMapper.INSTANCE;
    }

    @Override
    public Result<Void, String> delete(int id) {
        final var userErrorMessage = "Error deleting Ingredient";
        try (var unitOfWork = unitOfWorkFactory.Create()) {
            var guardIfIngredientUsedInRecipesResult = guardIfIngredientUsedInRecipes(unitOfWork, id);
            if (!(guardIfIngredientUsedInRecipesResult instanceof Result.Success<Void, String>)) {
                return guardIfIngredientUsedInRecipesResult;
            }

            var ingredientRepository = unitOfWork.getRepository(IngredientRepository.class);
            var ingredientDeleteResult = ingredientRepository.delete(id);
            if (!(ingredientDeleteResult instanceof Result.Success<Void, String>)) {
                return logAndReturnError(
                        ErrorMessageFormatter.formatError(String.format("Error deleting Ingredient with ID %d: %s", id, ((Result.Error<Void, String>) ingredientDeleteResult).error())),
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
                    ErrorMessageFormatter.formatError(String.format("Error deleting Ingredient with ID %d: %s", id, e.getMessage())),
                    userErrorMessage);
        }
    }

    @Override
    public Result<IngredientModel, String> get(int id) {
        final var userErrorMessage = "Error getting Ingredient";

        try (var unitOfWork = unitOfWorkFactory.Create()) {
            var ingredientRepository = unitOfWork.getRepository(IngredientRepository.class);
            var ingredientEntityResult = ingredientRepository.getById(id);

            if (!(ingredientEntityResult instanceof Result.Success<IngredientEntity, String> success)) {
                return logAndReturnError(
                        ErrorMessageFormatter.formatError(String.format("Error retrieving Ingredient with ID %d: %s", id, ((Result.Error<IngredientEntity, String>) ingredientEntityResult).error())),
                        userErrorMessage
                );
            }
            return new Result.Success<>(ingredientMapper.toModel(success.result()));
        } catch (UnitOfWorkException e) {
            return logAndReturnError(
                    ErrorMessageFormatter.formatError(String.format("Error creating UnitOfWork: %s", e.getMessage())),
                    userErrorMessage
            );
        } catch (Exception e) {
            return logAndReturnError(
                    ErrorMessageFormatter.formatError(String.format("Error getting Ingredient with ID %d: %s", id, e.getMessage())),
                    userErrorMessage
            );
        }
    }

    @Override
    public Result<IngredientModel, String> getByName(String name) {
        final var userErrorMessage = "Error getting Ingredient by name";

        try (var unitOfWork = unitOfWorkFactory.Create()) {
            var ingredientRepository = unitOfWork.getRepository(IngredientRepository.class);
            var ingredientEntityResult = ingredientRepository.getByName(name);

            if (!(ingredientEntityResult instanceof Result.Success<IngredientEntity, String> success)) {
                return logAndReturnError(
                        ErrorMessageFormatter.formatError(
                                String.format("Error retrieving Ingredient with name '%s': %s",
                                        name, ((Result.Error<IngredientEntity, String>) ingredientEntityResult).error())
                        ),
                        userErrorMessage
                );
            }

            return new Result.Success<>(ingredientMapper.toModel(success.result()));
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
                            String.format("Error getting Ingredient with name '%s': %s",
                                    name, e.getMessage())
                    ),
                    userErrorMessage
            );
        }
    }

    @Override
    public Result<List<IngredientModel>, String> getAll() {
        final var userErrorMessage = "Error getting Ingredients";

        try (var unitOfWork = unitOfWorkFactory.Create()) {
            var ingredientRepository = unitOfWork.getRepository(IngredientRepository.class);
            var ingredientEntityResult = ingredientRepository.getAll();
            if (!(ingredientEntityResult instanceof Result.Success<List<IngredientEntity>, String> result)) {
                return logAndReturnError(
                        ErrorMessageFormatter.formatError(String.format("Error retrieving Ingredient list: %s", ((Result.Error<List<IngredientEntity>, String>) ingredientEntityResult).error())),
                        userErrorMessage
                );
            }
            return new Result.Success<>(ingredientMapper.toModelList(result.result()));
        } catch (UnitOfWorkException e) {
            return logAndReturnError(
                    ErrorMessageFormatter.formatError(String.format("Error creating UnitOfWork: %s", e.getMessage())),
                    userErrorMessage
            );
        } catch (Exception e) {
            return logAndReturnError(
                    ErrorMessageFormatter.formatError(String.format("Error retrieving Ingredient list: %s", e.getMessage())),
                    userErrorMessage
            );
        }
    }

    @Override
    public Result<IngredientModel, List<String>> save(IngredientModel model) {
        var validationResult = validate(model);

        if (validationResult instanceof Result.Error<Boolean, List<String>> error) {
            return new Result.Error<>(error.error());
        }

        var userErrorMessage = String.format("Error saving Ingredient: %s", model.name());

        try (var unitOfWork = unitOfWorkFactory.Create()) {
            var ingredientRepository = unitOfWork.getRepository(IngredientRepository.class);
            var ingredientEntity = ingredientMapper.toEntity(model);

            var guardIfIngredientNameAlreadyUsedResult = guardIfIngredientNameAlreadyUsed(ingredientRepository, model.name(), model.id());

            if (!(guardIfIngredientNameAlreadyUsedResult instanceof Result.Success<Void, String>)) {
                return new Result.Error<>(List.of(((Result.Error<Void, String>) guardIfIngredientNameAlreadyUsedResult).error()));
            }

            var saveResult = ingredientRepository.add(ingredientEntity);

            if (!(saveResult instanceof Result.Success<IngredientEntity, String> result)) {
                return logAndReturnErrors(
                        ErrorMessageFormatter.formatError(String.format("Error saving Ingredient: %s", ((Result.Error<IngredientEntity, String>) saveResult).error())),
                        userErrorMessage
                );
            }
            unitOfWork.commit();
            return new Result.Success<>(ingredientMapper.toModel(result.result()));
        } catch (UnitOfWorkException e) {
            return logAndReturnErrors(
                    ErrorMessageFormatter.formatError(String.format("Error creating UnitOfWork: %s", e.getMessage())),
                    userErrorMessage
            );
        } catch (Exception e) {
            return logAndReturnErrors(
                    ErrorMessageFormatter.formatError(String.format("Error saving Ingredient: %s", e.getMessage())),
                    userErrorMessage
            );
        }
    }

    @Override
    public Result<IngredientModel, List<String>> update(IngredientModel model) {
        var validationResult = validate(model);

        if (validationResult instanceof Result.Error<Boolean, List<String>> error) {
            return new Result.Error<>(error.error());
        }

        var userErrorMessage = String.format("Error updating Ingredient: %s", model.name());

        try (var unitOfWork = unitOfWorkFactory.Create()) {
            var ingredientRepository = unitOfWork.getRepository(IngredientRepository.class);

            var guardIfIngredientNameAlreadyUsedResult = guardIfIngredientNameAlreadyUsed(ingredientRepository, model.name(), model.id());

            if (!(guardIfIngredientNameAlreadyUsedResult instanceof Result.Success<Void, String>)) {
                return new Result.Error<>(List.of(((Result.Error<Void, String>) guardIfIngredientNameAlreadyUsedResult).error()));
            }

            var getByIdResult = ingredientRepository.getById(model.id());

            if (!(getByIdResult instanceof Result.Success<IngredientEntity, String>)) {
                return logAndReturnErrors(
                        ErrorMessageFormatter.formatError(String.format("Error retrieving Ingredient with ID %d: %s", model.id(), ((Result.Error<IngredientEntity, String>) getByIdResult).error())),
                        userErrorMessage
                );
            }

            var updateResult = ingredientRepository.update(ingredientMapper.toEntity(model));
            if (!(updateResult instanceof Result.Success<IngredientEntity, String> updateResultInstance)) {
                return logAndReturnErrors(
                        ErrorMessageFormatter.formatError(String.format("Error updating Ingredient: %s", ((Result.Error<IngredientEntity, String>) updateResult).error())),
                        userErrorMessage
                );
            }

            unitOfWork.commit();
            return new Result.Success<>(ingredientMapper.toModel(updateResultInstance.result()));

        } catch (UnitOfWorkException e) {
            return logAndReturnErrors(
                    ErrorMessageFormatter.formatError(String.format("Error creating UnitOfWork: %s", e.getMessage())),
                    userErrorMessage
            );
        } catch (Exception e) {
            return logAndReturnErrors(
                    ErrorMessageFormatter.formatError(String.format("Error updating Ingredient: %s", e.getMessage())),
                    userErrorMessage
            );
        }
    }

    private Result<Void, String> guardIfIngredientUsedInRecipes(UnitOfWork unitOfWork, int ingredientId) {
        var recipeRepository = unitOfWork.getRepository(RecipeIngredientRepository.class);
        var recipeIngredientsResult = recipeRepository.getByIngredientId(ingredientId);

        if (!(recipeIngredientsResult instanceof Result.Success<List<RecipeIngredientEntity>, String> successResult)) {
            final var userErrorMessage = "Error getting Ingredient";
            return logAndReturnError(
                    ErrorMessageFormatter.formatError(String.format("Error retrieving RecipeIngredients for Ingredient with ID %d: %s",
                            ingredientId, ((Result.Error<List<RecipeIngredientEntity>, String>) recipeIngredientsResult).error())),
                    userErrorMessage);
        }

        if (!successResult.result().isEmpty()) {
            final var userErrorMessageIngredientUsedInRecipes = "Error deleting Ingredient - it is assigned to recipes";
            return logAndReturnError(
                    ErrorMessageFormatter.formatError(String.format("Cannot delete Ingredient with ID %d because it is used in existing recipes.",
                            ingredientId)),
                    userErrorMessageIngredientUsedInRecipes);
        }

        return Result.success(null);
    }

    private Result<Void, String> guardIfIngredientNameAlreadyUsed(IngredientRepository ingredientRepository, String ingredientName, int ingredientId) {
        var ingredientFetchByNameResult = ingredientRepository.getByName(ingredientName);

        if (ingredientFetchByNameResult instanceof Result.Success<IngredientEntity, String> ingredientWithIdenticalNameExists) {
            final var userErrorMessage = String.format("Ingredient with name %s exists", ingredientName);

            if (ingredientWithIdenticalNameExists.result().id() != ingredientId) {
                return logAndReturnError(
                        ErrorMessageFormatter.formatError(String.format("Ingredient with name %s exists", ingredientName)),
                        userErrorMessage);
            }
        }

        return Result.success(null);
    }
}
