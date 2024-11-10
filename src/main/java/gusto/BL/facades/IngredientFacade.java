package gusto.BL.facades;

import com.github.sviperll.result4j.Result;
import gusto.BL.facades.interfaces.IIngredientFacade;
import gusto.BL.mappers.IngredientMapper;
import gusto.BL.models.IngredientModel;
import gusto.COMMON.utils.error_message_formatter.ErrorMessageFormatter;
import gusto.COMMON.utils.logger.interfaces.Logger;
import gusto.DAL.entities.IngredientEntity;
import gusto.DAL.repository.interfaces.IngredientRepository;
import gusto.DAL.unit_of_work.exceptions.UnitOfWorkException;
import gusto.DAL.unit_of_work.factories.interfaces.UnitOfWorkFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class IngredientFacade extends FacadeBase implements IIngredientFacade {

    private final IngredientMapper ingredientMapper;
    private final UnitOfWorkFactory unitOfWorkFactory;

    @Autowired
    public IngredientFacade(UnitOfWorkFactory unitOfWorkFactory, Logger logger) {
        super(logger);
        ingredientMapper = IngredientMapper.INSTANCE;
        this.unitOfWorkFactory = unitOfWorkFactory;
    }

    @Override
    public Result<Void, String> delete(int id) {
        final String userErrorMessage = "Error deleting Ingredient";
        try (var unitOfWork = unitOfWorkFactory.Create()) {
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
        try (var unitOfWork = unitOfWorkFactory.Create()) {
            var ingredientRepository = unitOfWork.getRepository(IngredientRepository.class);
            Result<IngredientEntity, String> ingredientEntityResult = ingredientRepository.getById(id);
            if (ingredientEntityResult instanceof Result.Success<IngredientEntity, String> success) {
                return new Result.Success<>(ingredientMapper.toModel(success.result()));
            } else if (ingredientEntityResult instanceof Result.Error<IngredientEntity, String> error) {
                logger.logError(ErrorMessageFormatter.formatError(String.format("Error retrieving Ingredient with ID %d: %s", id, error.error())));
                return new Result.Error<>(String.format("Error retrieving Ingredient with ID %d: %s", id, error.error()));
            }
            logger.logError(ErrorMessageFormatter.formatError(String.format("Unexpected result type for ID %d", id)));
            return new Result.Error<>(String.format("Unexpected result type for ID %d", id));
        } catch (UnitOfWorkException e) {
            logger.logError(ErrorMessageFormatter.formatError(String.format("Error creating UnitOfWork: %s", e.getMessage())));
            return new Result.Error<>(String.format("Error creating UnitOfWork: %s", e.getMessage()));
        } catch (Exception e) {
            logger.logError(ErrorMessageFormatter.formatError(String.format("Error getting Ingredient with ID %d: %s", id, e.getMessage())));
            return new Result.Error<>(String.format("Error getting Ingredient with ID %d: %s", id, e.getMessage()));
        }
    }

    @Override
    public Result<List<IngredientModel>, String> getAll() {
        try (var unitOfWork = unitOfWorkFactory.Create()) {
            var ingredientRepository = unitOfWork.getRepository(IngredientRepository.class);
            Result<List<IngredientEntity>, String> ingredientEntityResult = ingredientRepository.getAll();

            if (ingredientEntityResult instanceof Result.Success<List<IngredientEntity>, String> success) {
                return new Result.Success<>(ingredientMapper.toModelList(success.result()));
            } else if (ingredientEntityResult instanceof Result.Error<List<IngredientEntity>, String> error) {
                logger.logError(ErrorMessageFormatter.formatError(String.format("Error retrieving Ingredient list: %s", error.error())));
                return new Result.Error<>(String.format("Error retrieving Ingredient list: %s", error.error()));
            }
            logger.logError(ErrorMessageFormatter.formatError("Unexpected result type"));
            return new Result.Error<>("Unexpected result type");
        } catch (UnitOfWorkException e) {
            logger.logError(ErrorMessageFormatter.formatError(String.format("Error creating UnitOfWork: %s", e.getMessage())));
            return new Result.Error<>(String.format("Error creating UnitOfWork: %s", e.getMessage()));
        } catch (Exception e) {
            logger.logError(ErrorMessageFormatter.formatError(String.format("Error retrieving Ingredient list: %s", e.getMessage())));
            return new Result.Error<>(String.format("Error retrieving Ingredient list: %s", e.getMessage()));
        }
    }

    @Override
    public Result<IngredientModel, List<String>> save(IngredientModel model) {
        Result<Boolean, List<String>> validationResult = validate(model);

        if (validationResult instanceof Result.Error<Boolean, List<String>> error) {
            return new Result.Error<>(error.error());
        }

        try (var unitOfWork = unitOfWorkFactory.Create()) {
            var ingredientRepository = unitOfWork.getRepository(IngredientRepository.class);
            IngredientEntity ingredientEntity = ingredientMapper.toEntity(model);
            var saveResult = ingredientRepository.add(ingredientEntity);
            if (saveResult instanceof Result.Success<IngredientEntity, String> success) {
                unitOfWork.commit();
                return new Result.Success<>(ingredientMapper.toModel(success.result()));
            } else if (saveResult instanceof Result.Error<IngredientEntity, String> error) {
                logger.logError(ErrorMessageFormatter.formatError(String.format("Error saving ingredient: %s", error.error())));
                return new Result.Error<>(List.of(String.format("Error saving ingredient: %s", error.error())));
            }
            logger.logError(ErrorMessageFormatter.formatError("Unexpected result type when saving ingredient"));
            return new Result.Error<>(List.of("Unexpected result type when saving ingredient"));
        } catch (UnitOfWorkException e) {
            logger.logError(ErrorMessageFormatter.formatError(String.format("Error creating UnitOfWork: %s", e.getMessage())));
            return new Result.Error<>(List.of(String.format("Error creating UnitOfWork: %s", e.getMessage())));
        } catch (Exception e) {
            logger.logError(ErrorMessageFormatter.formatError(String.format("Error saving ingredient: %s", e.getMessage())));
            return new Result.Error<>(List.of(String.format("Error saving ingredient: %s", e.getMessage())));
        }
    }

    @Override
    public Result<IngredientModel, List<String>> update(IngredientModel model) {
        Result<Boolean, List<String>> validationResult = validate(model);

        if (validationResult instanceof Result.Error<Boolean, List<String>> error) {
            return new Result.Error<>(error.error());
        }

        try (var unitOfWork = unitOfWorkFactory.Create()) {
            var ingredientRepository = unitOfWork.getRepository(IngredientRepository.class);

            Result<IngredientEntity, String> ingredientEntityResult = ingredientRepository.getById(model.id());

            if (ingredientEntityResult instanceof Result.Success<IngredientEntity, String>) {
                Result<IngredientEntity, String> updateResult = ingredientRepository.update(ingredientMapper.toEntity(model));
                if (updateResult instanceof Result.Success<IngredientEntity, String> updatedSuccess) {
                    unitOfWork.commit();
                    return new Result.Success<>(ingredientMapper.toModel(updatedSuccess.result()));
                } else if (updateResult instanceof Result.Error<IngredientEntity, String> updateError) {
                    logger.logError(ErrorMessageFormatter.formatError(String.format("Error updating ingredient: %s", updateError.error())));
                    return new Result.Error<>(List.of(String.format("Error updating ingredient: %s", updateError.error())));
                }
                logger.logError(ErrorMessageFormatter.formatError("Unexpected result type when updating ingredient"));
                return new Result.Error<>(List.of("Unexpected result type when updating ingredient"));
            } else if (ingredientEntityResult instanceof Result.Error<IngredientEntity, String> error) {
                logger.logError(ErrorMessageFormatter.formatError(String.format("Error retrieving Ingredient with ID %d: %s", model.id(), error.error())));
                return new Result.Error<>(List.of(String.format("Error retrieving Ingredient with ID %d: %s", model.id(), error.error())));
            }
            logger.logError(ErrorMessageFormatter.formatError(String.format("Unexpected result type for ID %d", model.id())));
            return new Result.Error<>(List.of(String.format("Unexpected result type for ID %d", model.id())));
        } catch (UnitOfWorkException e) {
            logger.logError(ErrorMessageFormatter.formatError(String.format("Error creating UnitOfWork: %s", e.getMessage())));
            return new Result.Error<>(List.of(String.format("Error creating UnitOfWork: %s", e.getMessage())));
        } catch (Exception e) {
            logger.logError(ErrorMessageFormatter.formatError(String.format("Error updating ingredient: %s", e.getMessage())));
            return new Result.Error<>(List.of(String.format("Error updating ingredient: %s", e.getMessage())));
        }
    }
}
