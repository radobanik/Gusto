package gusto.business.facades;

import com.github.sviperll.result4j.Result;
import gusto.business.facades.interfaces.IUnitFacade;
import gusto.business.mappers.UnitMapper;
import gusto.business.models.UnitModel;
import gusto.common.utils.error_message_formatter.ErrorMessageFormatter;
import gusto.common.utils.logger.interfaces.Logger;
import gusto.persistence.entities.RecipeIngredientEntity;
import gusto.persistence.entities.UnitEntity;
import gusto.persistence.repository.interfaces.RecipeIngredientRepository;
import gusto.persistence.repository.interfaces.UnitRepository;
import gusto.persistence.unit_of_work.exceptions.UnitOfWorkException;
import gusto.persistence.unit_of_work.factories.interfaces.UnitOfWorkFactory;
import gusto.persistence.unit_of_work.interfaces.UnitOfWork;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class UnitFacade extends FacadeBase implements IUnitFacade {

    private final UnitMapper unitMapper;

    @Autowired
    public UnitFacade(UnitOfWorkFactory unitOfWorkFactory, Logger logger) {
        super(unitOfWorkFactory, logger);
        unitMapper = UnitMapper.INSTANCE;
    }

    @Override
    public Result<Void, String> delete(int id) {
        final var userErrorMessage = "Error deleting Unit";

        try (var unitOfWork = unitOfWorkFactory.Create()) {
            var guardIfUnitUsedInRecipesResult = guardIfUnitUsedInRecipes(unitOfWork, id);
            if (!(guardIfUnitUsedInRecipesResult instanceof Result.Success<Void, String>)) {
                return guardIfUnitUsedInRecipesResult;
            }

            var unitRepository = unitOfWork.getRepository(UnitRepository.class);
            var unitDeleteResult = unitRepository.delete(id);
            if (!(unitDeleteResult instanceof Result.Success<Void, String>)) {
                return logAndReturnError(
                        ErrorMessageFormatter.formatError(String.format("Error deleting Unit with ID %d: %s", id, ((Result.Error<Void, String>) unitDeleteResult).error())),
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
                    ErrorMessageFormatter.formatError(String.format("Error deleting Unit with ID %d: %s", id, e.getMessage())),
                    userErrorMessage);
        }
    }

    @Override
    public Result<UnitModel, String> get(int id) {
        final var userErrorMessage = "Error getting Unit";

        try (var unitOfWork = unitOfWorkFactory.Create()) {
            var unitRepository = unitOfWork.getRepository(UnitRepository.class);
            var unitEntityResult = unitRepository.getById(id);
            if (!(unitEntityResult instanceof Result.Success<UnitEntity, String> success)) {
                return logAndReturnError(
                        ErrorMessageFormatter.formatError(String.format("Error retrieving Unit with ID %d: %s", id, ((Result.Error<UnitEntity, String>) unitEntityResult).error())),
                        userErrorMessage
                );
            }
            return new Result.Success<>(unitMapper.toModel(success.result()));
        } catch (UnitOfWorkException e) {
            return logAndReturnError(
                    ErrorMessageFormatter.formatError(String.format("Error creating UnitOfWork: %s", e.getMessage())),
                    userErrorMessage
            );
        } catch (Exception e) {
            return logAndReturnError(
                    ErrorMessageFormatter.formatError(String.format("Error getting Unit with ID %d: %s", id, e.getMessage())),
                    userErrorMessage
            );
        }
    }

    @Override
    public Result<UnitModel, String> getByName(String name) {
        final var userErrorMessage = "Error getting Unit by name";

        try (var unitOfWork = unitOfWorkFactory.Create()) {
            var unitRepository = unitOfWork.getRepository(UnitRepository.class);
            var unitEntityResult = unitRepository.getByName(name);

            if (!(unitEntityResult instanceof Result.Success<UnitEntity, String> success)) {
                return logAndReturnError(
                        ErrorMessageFormatter.formatError(
                                String.format("Error retrieving Unit with name '%s': %s",
                                        name, ((Result.Error<UnitEntity, String>) unitEntityResult).error())
                        ),
                        userErrorMessage
                );
            }

            return new Result.Success<>(unitMapper.toModel(success.result()));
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
                            String.format("Error getting Unit with name '%s': %s",
                                    name, e.getMessage())
                    ),
                    userErrorMessage
            );
        }
    }

    @Override
    public Result<List<UnitModel>, String> getAll() {
        final var userErrorMessage = "Error getting Units";

        try (var unitOfWork = unitOfWorkFactory.Create()) {
            var unitRepository = unitOfWork.getRepository(UnitRepository.class);
            var unitEntityResult = unitRepository.getAll();
            if (!(unitEntityResult instanceof Result.Success<List<UnitEntity>, String> result)) {
                return logAndReturnError(
                        ErrorMessageFormatter.formatError(String.format("Error retrieving Unit list: %s", ((Result.Error<List<UnitEntity>, String>) unitEntityResult).error())),
                        userErrorMessage
                );
            }
            return new Result.Success<>(unitMapper.toModelList(result.result()));
        } catch (UnitOfWorkException e) {
            return logAndReturnError(
                    ErrorMessageFormatter.formatError(String.format("Error creating UnitOfWork: %s", e.getMessage())),
                    userErrorMessage
            );
        } catch (Exception e) {
            return logAndReturnError(
                    ErrorMessageFormatter.formatError(String.format("Error retrieving Unit list: %s", e.getMessage())),
                    userErrorMessage
            );
        }
    }

    @Override
    public Result<UnitModel, List<String>> save(UnitModel model) {
        var validationResult = validate(model);

        if (validationResult instanceof Result.Error<Boolean, List<String>> error) {
            return new Result.Error<>(error.error());
        }

        var userErrorMessage = String.format("Error saving Unit: %s", model.name());

        try (var unitOfWork = unitOfWorkFactory.Create()) {
            var unitRepository = unitOfWork.getRepository(UnitRepository.class);

            var guardIfUnitNameAlreadyUsedResult = guardIfUnitNameAlreadyUsed(unitRepository, model.name(), model.id());

            if (!(guardIfUnitNameAlreadyUsedResult instanceof Result.Success<Void, String>)) {
                return new Result.Error<>(List.of(((Result.Error<Void, String>) guardIfUnitNameAlreadyUsedResult).error()));
            }

            var saveResult = unitRepository.add(unitMapper.toEntity(model));

            if (!(saveResult instanceof Result.Success<UnitEntity, String> result)) {
                return logAndReturnErrors(
                        ErrorMessageFormatter.formatError(String.format("Error saving Unit: %s", ((Result.Error<UnitEntity, String>) saveResult).error())),
                        userErrorMessage
                );
            }

            unitOfWork.commit();
            return new Result.Success<>(unitMapper.toModel(result.result()));
        } catch (UnitOfWorkException e) {
            return logAndReturnErrors(
                    ErrorMessageFormatter.formatError(String.format("Error creating UnitOfWork: %s", e.getMessage())),
                    userErrorMessage
            );
        } catch (Exception e) {
            return logAndReturnErrors(
                    ErrorMessageFormatter.formatError(String.format("Error saving Unit: %s", e.getMessage())),
                    userErrorMessage
            );
        }
    }

    @Override
    public Result<UnitModel, List<String>> update(UnitModel model) {
        var validationResult = validate(model);

        if (validationResult instanceof Result.Error<Boolean, List<String>> error) {
            return new Result.Error<>(error.error());
        }

        var userErrorMessage = String.format("Error updating Unit: %s", model.name());

        try (var unitOfWork = unitOfWorkFactory.Create()) {
            var unitRepository = unitOfWork.getRepository(UnitRepository.class);

            var guardIfUnitNameAlreadyUsedResult = guardIfUnitNameAlreadyUsed(unitRepository, model.name(), model.id());

            if (!(guardIfUnitNameAlreadyUsedResult instanceof Result.Success<Void, String>)) {
                return new Result.Error<>(List.of(((Result.Error<Void, String>) guardIfUnitNameAlreadyUsedResult).error()));
            }

            var getByIdResult = unitRepository.getById(model.id());

            if (!(getByIdResult instanceof Result.Success<UnitEntity, String>)) {
                return logAndReturnErrors(
                        ErrorMessageFormatter.formatError(String.format("Error retrieving Unit with ID %d: %s", model.id(), ((Result.Error<UnitEntity, String>) getByIdResult).error())),
                        userErrorMessage
                );
            }

            var updateResult = unitRepository.update(unitMapper.toEntity(model));
            if (!(updateResult instanceof Result.Success<UnitEntity, String> updateResultInstance)) {
                return logAndReturnErrors(
                        ErrorMessageFormatter.formatError(String.format("Error updating Unit: %s", ((Result.Error<UnitEntity, String>) updateResult).error())),
                        userErrorMessage
                );
            }

            unitOfWork.commit();
            return new Result.Success<>(unitMapper.toModel(updateResultInstance.result()));

        } catch (UnitOfWorkException e) {
            return logAndReturnErrors(
                    ErrorMessageFormatter.formatError(String.format("Error creating UnitOfWork: %s", e.getMessage())),
                    userErrorMessage
            );
        } catch (Exception e) {
            return logAndReturnErrors(
                    ErrorMessageFormatter.formatError(String.format("Error updating Unit: %s", e.getMessage())),
                    userErrorMessage
            );
        }
    }

    private Result<Void, String> guardIfUnitUsedInRecipes(UnitOfWork unitOfWork, int unitId) {
        var recipeRepository = unitOfWork.getRepository(RecipeIngredientRepository.class);
        var recipeIngredientsResult = recipeRepository.getByUnitId(unitId);

        if (!(recipeIngredientsResult instanceof Result.Success<List<RecipeIngredientEntity>, String> successResult)) {
            final var userErrorMessage = "Error getting Unit";
            return logAndReturnError(
                    ErrorMessageFormatter.formatError(String.format("Error retrieving RecipeIngredients for Unit with ID %d: %s",
                            unitId, ((Result.Error<List<RecipeIngredientEntity>, String>) recipeIngredientsResult).error())),
                    userErrorMessage);
        }

        if (!successResult.result().isEmpty()) {
            final var userErrorMessageIngredientUsedInRecipes = "Error deleting Unit - it is assigned to recipes";
            return logAndReturnError(
                    ErrorMessageFormatter.formatError(String.format("Cannot delete Unit with ID %d because it is used in existing recipes.",
                            unitId)),
                    userErrorMessageIngredientUsedInRecipes);
        }

        return Result.success(null);
    }

    private Result<Void, String> guardIfUnitNameAlreadyUsed(UnitRepository unitRepository, String unitName, int unitId) {
        var unitFetchByNameResult = unitRepository.getByName(unitName);

        if (unitFetchByNameResult instanceof Result.Success<UnitEntity, String> unitWithIdenticalNameExists) {
            final var userErrorMessage = String.format("Unit with name %s exists", unitName);

            if (unitWithIdenticalNameExists.result().id() != unitId) {
                return logAndReturnError(
                        ErrorMessageFormatter.formatError(String.format("Unit with name %s exists", unitName)),
                        userErrorMessage);
            }
        }

        return Result.success(null);
    }
}
