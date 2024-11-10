package gusto.BL.facades;

import com.github.sviperll.result4j.Result;
import gusto.BL.facades.interfaces.IRecipeFacade;
import gusto.BL.mappers.RecipeMapper;
import gusto.BL.models.RecipeDetailModel;
import gusto.BL.models.RecipeListModel;
import gusto.COMMON.utils.error_message_formatter.ErrorMessageFormatter;
import gusto.COMMON.utils.logger.interfaces.Logger;
import gusto.DAL.entities.RecipeEntity;
import gusto.DAL.repository.interfaces.RecipeRepository;
import gusto.DAL.unit_of_work.exceptions.UnitOfWorkException;
import gusto.DAL.unit_of_work.factories.interfaces.UnitOfWorkFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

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
        try (var unitOfWork = unitOfWorkFactory.Create()) {
            var recipeRepository = unitOfWork.getRepository(RecipeRepository.class);
            Result<RecipeEntity, String> recipeEntityResult = recipeRepository.getById(id);

            if (recipeEntityResult instanceof Result.Success<RecipeEntity, String> success) {
                return new Result.Success<>(recipeMapper.toDetailModel(success.result()));
            } else if (recipeEntityResult instanceof Result.Error<RecipeEntity, String> error) {
                logger.logError(ErrorMessageFormatter.formatError(String.format("Error retrieving Recipe with ID %d: %s", id, error.error())));
                return new Result.Error<>(String.format("Error retrieving Recipe with ID %d: %s", id, error.error()));
            }
            logger.logError(ErrorMessageFormatter.formatError(String.format("Unexpected result type for ID %d", id)));
            return new Result.Error<>(String.format("Unexpected result type for ID %d", id));
        } catch (UnitOfWorkException e) {
            logger.logError(ErrorMessageFormatter.formatError(String.format("Error creating UnitOfWork: %s", e.getMessage())));
            return new Result.Error<>(String.format("Error creating UnitOfWork: %s", e.getMessage()));
        } catch (Exception e) {
            logger.logError(ErrorMessageFormatter.formatError(String.format("Error getting Recipe with ID %d: %s", id, e.getMessage())));
            return new Result.Error<>(String.format("Error getting Recipe with ID %d: %s", id, e.getMessage()));
        }
    }

    @Override
    public Result<List<RecipeListModel>, String> getAll() {
        try (var unitOfWork = unitOfWorkFactory.Create()) {
            var recipeRepository = unitOfWork.getRepository(RecipeRepository.class);
            Result<List<RecipeEntity>, String> recipeEntityResult = recipeRepository.getAll();

            if (recipeEntityResult instanceof Result.Success<List<RecipeEntity>, String> success) {
                return new Result.Success<>(recipeMapper.toListModelList(success.result()));
            } else if (recipeEntityResult instanceof Result.Error<List<RecipeEntity>, String> error) {
                logger.logError(ErrorMessageFormatter.formatError(String.format("Error retrieving Recipe list: %s", error.error())));
                return new Result.Error<>(String.format("Error retrieving Recipe list: %s", error.error()));
            }
            logger.logError(ErrorMessageFormatter.formatError("Unexpected result type"));
            return new Result.Error<>("Unexpected result type");
        } catch (UnitOfWorkException e) {
            logger.logError(ErrorMessageFormatter.formatError(String.format("Error creating UnitOfWork: %s", e.getMessage())));
            return new Result.Error<>(String.format("Error creating UnitOfWork: %s", e.getMessage()));
        } catch (Exception e) {
            logger.logError(ErrorMessageFormatter.formatError(String.format("Error retrieving Recipe list: %s", e.getMessage())));
            return new Result.Error<>(String.format("Error retrieving Recipe list: %s", e.getMessage()));
        }
    }

    @Override
    public Result<RecipeDetailModel, List<String>> save(RecipeDetailModel model) {
        Result<Boolean, List<String>> validationResult = validate(model);

        if (validationResult instanceof Result.Error<Boolean, List<String>> error) {
            return new Result.Error<>(error.error());
        }

        try (var unitOfWork = unitOfWorkFactory.Create()) {
            var recipeRepository = unitOfWork.getRepository(RecipeRepository.class);
            RecipeEntity recipeEntity = recipeMapper.toEntity(model);
            var saveResult = recipeRepository.add(recipeEntity);

            if (saveResult instanceof Result.Success<RecipeEntity, String> success) {
                unitOfWork.commit();
                return new Result.Success<>(recipeMapper.toDetailModel(success.result()));
            } else if (saveResult instanceof Result.Error<RecipeEntity, String> error) {
                logger.logError(ErrorMessageFormatter.formatError(String.format("Error saving recipe: %s", error.error())));
                return new Result.Error<>(List.of(String.format("Error saving recipe: %s", error.error())));
            }
            logger.logError(ErrorMessageFormatter.formatError("Unexpected result type when saving recipe"));
            return new Result.Error<>(List.of("Unexpected result type when saving recipe"));
        } catch (UnitOfWorkException e) {
            logger.logError(ErrorMessageFormatter.formatError(String.format("Error creating UnitOfWork: %s", e.getMessage())));
            return new Result.Error<>(List.of(String.format("Error creating UnitOfWork: %s", e.getMessage())));
        } catch (Exception e) {
            logger.logError(ErrorMessageFormatter.formatError(String.format("Error saving recipe: %s", e.getMessage())));
            return new Result.Error<>(List.of(String.format("Error saving recipe: %s", e.getMessage())));
        }
    }

    @Override
    public Result<RecipeDetailModel, List<String>> update(RecipeDetailModel model) {
        Result<Boolean, List<String>> validationResult = validate(model);

        if (validationResult instanceof Result.Error<Boolean, List<String>> error) {
            return new Result.Error<>(error.error());
        }

        try (var unitOfWork = unitOfWorkFactory.Create()) {
            var recipeRepository = unitOfWork.getRepository(RecipeRepository.class);
            Result<RecipeEntity, String> recipeEntityResult = recipeRepository.getById(model.id());

            if (recipeEntityResult instanceof Result.Success<RecipeEntity, String>) {
                Result<RecipeEntity, String> updateResult = recipeRepository.update(recipeMapper.toEntity(model));
                if (updateResult instanceof Result.Success<RecipeEntity, String> updatedSuccess) {
                    unitOfWork.commit();
                    return new Result.Success<>(recipeMapper.toDetailModel(updatedSuccess.result()));
                } else if (updateResult instanceof Result.Error<RecipeEntity, String> updateError) {
                    logger.logError(ErrorMessageFormatter.formatError(String.format("Error updating recipe: %s", updateError.error())));
                    return new Result.Error<>(List.of(String.format("Error updating recipe: %s", updateError.error())));
                }
                logger.logError(ErrorMessageFormatter.formatError("Unexpected result type when updating recipe"));
                return new Result.Error<>(List.of("Unexpected result type when updating recipe"));
            } else if (recipeEntityResult instanceof Result.Error<RecipeEntity, String> error) {
                logger.logError(ErrorMessageFormatter.formatError(String.format("Error retrieving Recipe with ID %d: %s", model.id(), error.error())));
                return new Result.Error<>(List.of(String.format("Error retrieving Recipe with ID %d: %s", model.id(), error.error())));
            }
            logger.logError(ErrorMessageFormatter.formatError(String.format("Unexpected result type for ID %d", model.id())));
            return new Result.Error<>(List.of(String.format("Unexpected result type for ID %d", model.id())));
        } catch (UnitOfWorkException e) {
            logger.logError(ErrorMessageFormatter.formatError(String.format("Error creating UnitOfWork: %s", e.getMessage())));
            return new Result.Error<>(List.of(String.format("Error creating UnitOfWork: %s", e.getMessage())));
        } catch (Exception e) {
            logger.logError(ErrorMessageFormatter.formatError(String.format("Error updating recipe: %s", e.getMessage())));
            return new Result.Error<>(List.of(String.format("Error updating recipe: %s", e.getMessage())));
        }
    }
}
