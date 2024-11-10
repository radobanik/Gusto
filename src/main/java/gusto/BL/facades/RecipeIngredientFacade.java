package gusto.BL.facades;

import com.github.sviperll.result4j.Result;
import gusto.BL.facades.interfaces.IRecipeIngredientFacade;
import gusto.BL.mappers.RecipeIngredientMapper;
import gusto.BL.models.RecipeIngredientModel;
import gusto.COMMON.utils.error_message_formatter.ErrorMessageFormatter;
import gusto.COMMON.utils.logger.interfaces.Logger;
import gusto.DAL.entities.RecipeIngredientEntity;
import gusto.DAL.repository.interfaces.RecipeIngredientRepository;
import gusto.DAL.unit_of_work.exceptions.UnitOfWorkException;
import gusto.DAL.unit_of_work.factories.interfaces.UnitOfWorkFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class RecipeIngredientFacade extends FacadeBase implements IRecipeIngredientFacade {

    private final RecipeIngredientMapper recipeIngredientMapper;

    @Autowired
    public RecipeIngredientFacade(UnitOfWorkFactory unitOfWorkFactory, Logger logger) {
        super(unitOfWorkFactory, logger);
        recipeIngredientMapper = RecipeIngredientMapper.INSTANCE;
    }

    @Override
    public Result<Void, String> delete(int id) {
        final String userErrorMessage = "Error deleting ingredient from recipe";

        try (var unitOfWork = unitOfWorkFactory.Create()) {
            var recipeIngredientRepository = unitOfWork.getRepository(RecipeIngredientRepository.class);
            var recipeIngredientDeleteResult = recipeIngredientRepository.delete(id);
            if (!(recipeIngredientDeleteResult instanceof Result.Success<Void, String>)) {
                return logAndReturnError(
                        ErrorMessageFormatter.formatError(String.format("Error deleting RecipeIngredient with ID %d: %s", id, ((Result.Error<Void, String>) recipeIngredientDeleteResult).error())),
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
                    ErrorMessageFormatter.formatError(String.format("Error deleting RecipeIngredient with ID %d: %s", id, e.getMessage())),
                    userErrorMessage);
        }
    }

    @Override
    public Result<RecipeIngredientModel, String> get(int id) {
        try (var unitOfWork = unitOfWorkFactory.Create()) {
            var recipeIngredientRepository = unitOfWork.getRepository(RecipeIngredientRepository.class);
            Result<RecipeIngredientEntity, String> recipeIngredientEntityResult = recipeIngredientRepository.getById(id);
            if (recipeIngredientEntityResult instanceof Result.Success<RecipeIngredientEntity, String> success) {
                return new Result.Success<>(recipeIngredientMapper.toModel(success.result()));
            } else if (recipeIngredientEntityResult instanceof Result.Error<RecipeIngredientEntity, String> error) {
                logger.logError(ErrorMessageFormatter.formatError(String.format("Error retrieving RecipeIngredient with ID %d: %s", id, error.error())));
                return new Result.Error<>(String.format("Error retrieving RecipeIngredient with ID %d: %s", id, error.error()));
            }
            logger.logError(ErrorMessageFormatter.formatError(String.format("Unexpected result type for ID %d", id)));
            return new Result.Error<>(String.format("Unexpected result type for ID %d", id));
        } catch (UnitOfWorkException e) {
            logger.logError(ErrorMessageFormatter.formatError(String.format("Error creating UnitOfWork: %s", e.getMessage())));
            return new Result.Error<>(String.format("Error creating UnitOfWork: %s", e.getMessage()));
        } catch (Exception e) {
            logger.logError(ErrorMessageFormatter.formatError(String.format("Error getting RecipeIngredient with ID %d: %s", id, e.getMessage())));
            return new Result.Error<>(String.format("Error getting RecipeIngredient with ID %d: %s", id, e.getMessage()));
        }
    }

    @Override
    public Result<List<RecipeIngredientModel>, String> getAll() {
        try (var unitOfWork = unitOfWorkFactory.Create()) {
            var recipeIngredientRepository = unitOfWork.getRepository(RecipeIngredientRepository.class);
            Result<List<RecipeIngredientEntity>, String> recipeIngredientEntityResult = recipeIngredientRepository.getAll();

            if (recipeIngredientEntityResult instanceof Result.Success<List<RecipeIngredientEntity>, String> success) {
                return new Result.Success<>(recipeIngredientMapper.toModelList(success.result()));
            } else if (recipeIngredientEntityResult instanceof Result.Error<List<RecipeIngredientEntity>, String> error) {
                logger.logError(ErrorMessageFormatter.formatError(String.format("Error retrieving RecipeIngredient list: %s", error.error())));
                return new Result.Error<>(String.format("Error retrieving RecipeIngredient list: %s", error.error()));
            }
            logger.logError(ErrorMessageFormatter.formatError("Unexpected result type"));
            return new Result.Error<>("Unexpected result type");
        } catch (UnitOfWorkException e) {
            logger.logError(ErrorMessageFormatter.formatError(String.format("Error creating UnitOfWork: %s", e.getMessage())));
            return new Result.Error<>(String.format("Error creating UnitOfWork: %s", e.getMessage()));
        } catch (Exception e) {
            logger.logError(ErrorMessageFormatter.formatError(String.format("Error retrieving RecipeIngredient list: %s", e.getMessage())));
            return new Result.Error<>(String.format("Error retrieving RecipeIngredient list: %s", e.getMessage()));
        }
    }

    @Override
    public Result<RecipeIngredientModel, List<String>> save(RecipeIngredientModel model) {
        Result<Boolean, List<String>> validationResult = validate(model);
        if (validationResult instanceof Result.Error<Boolean, List<String>> error) {
            return new Result.Error<>(error.error());
        }

        try (var unitOfWork = unitOfWorkFactory.Create()) {
            var recipeIngredientRepository = unitOfWork.getRepository(RecipeIngredientRepository.class);
            RecipeIngredientEntity recipeIngredientEntity = recipeIngredientMapper.toEntity(model);
            var saveResult = recipeIngredientRepository.add(recipeIngredientEntity);

            if (saveResult instanceof Result.Success<RecipeIngredientEntity, String> success) {
                unitOfWork.commit();
                return new Result.Success<>(recipeIngredientMapper.toModel(success.result()));
            } else if (saveResult instanceof Result.Error<RecipeIngredientEntity, String> error) {
                logger.logError(ErrorMessageFormatter.formatError(String.format("Error saving RecipeIngredient: %s", error.error())));
                return new Result.Error<>(List.of(String.format("Error saving RecipeIngredient: %s", error.error())));
            }
            logger.logError(ErrorMessageFormatter.formatError("Unexpected result type when saving RecipeIngredient"));
            return new Result.Error<>(List.of("Unexpected result type when saving RecipeIngredient"));
        } catch (UnitOfWorkException e) {
            logger.logError(ErrorMessageFormatter.formatError(String.format("Error creating UnitOfWork: %s", e.getMessage())));
            return new Result.Error<>(List.of(String.format("Error creating UnitOfWork: %s", e.getMessage())));
        } catch (Exception e) {
            logger.logError(ErrorMessageFormatter.formatError(String.format("Error saving RecipeIngredient: %s", e.getMessage())));
            return new Result.Error<>(List.of(String.format("Error saving RecipeIngredient: %s", e.getMessage())));
        }
    }

    @Override
    public Result<RecipeIngredientModel, List<String>> update(RecipeIngredientModel model) {
        Result<Boolean, List<String>> validationResult = validate(model);
        if (validationResult instanceof Result.Error<Boolean, List<String>> error) {
            return new Result.Error<>(error.error());
        }

        try (var unitOfWork = unitOfWorkFactory.Create()) {
            var recipeIngredientRepository = unitOfWork.getRepository(RecipeIngredientRepository.class);
            Result<RecipeIngredientEntity, String> recipeIngredientEntityResult = recipeIngredientRepository.getById(model.id());

            if (recipeIngredientEntityResult instanceof Result.Success<RecipeIngredientEntity, String>) {
                Result<RecipeIngredientEntity, String> updateResult = recipeIngredientRepository.update(recipeIngredientMapper.toEntity(model));
                if (updateResult instanceof Result.Success<RecipeIngredientEntity, String> updatedSuccess) {
                    unitOfWork.commit();
                    return new Result.Success<>(recipeIngredientMapper.toModel(updatedSuccess.result()));
                } else if (updateResult instanceof Result.Error<RecipeIngredientEntity, String> updateError) {
                    logger.logError(ErrorMessageFormatter.formatError(String.format("Error updating RecipeIngredient: %s", updateError.error())));
                    return new Result.Error<>(List.of(String.format("Error updating RecipeIngredient: %s", updateError.error())));
                }
                logger.logError(ErrorMessageFormatter.formatError("Unexpected result type when updating RecipeIngredient"));
                return new Result.Error<>(List.of("Unexpected result type when updating RecipeIngredient"));
            } else if (recipeIngredientEntityResult instanceof Result.Error<RecipeIngredientEntity, String> error) {
                logger.logError(ErrorMessageFormatter.formatError(String.format("Error retrieving RecipeIngredient with ID %d: %s", model.id(), error.error())));
                return new Result.Error<>(List.of(String.format("Error retrieving RecipeIngredient with ID %d: %s", model.id(), error.error())));
            }
            logger.logError(ErrorMessageFormatter.formatError(String.format("Unexpected result type for ID %d", model.id())));
            return new Result.Error<>(List.of(String.format("Unexpected result type for ID %d", model.id())));
        } catch (UnitOfWorkException e) {
            logger.logError(ErrorMessageFormatter.formatError(String.format("Error creating UnitOfWork: %s", e.getMessage())));
            return new Result.Error<>(List.of(String.format("Error creating UnitOfWork: %s", e.getMessage())));
        } catch (Exception e) {
            logger.logError(ErrorMessageFormatter.formatError(String.format("Error updating RecipeIngredient: %s", e.getMessage())));
            return new Result.Error<>(List.of(String.format("Error updating RecipeIngredient: %s", e.getMessage())));
        }
    }
}
