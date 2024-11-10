package gusto.BL.facades;

import com.github.sviperll.result4j.Result;
import gusto.BL.facades.interfaces.IUnitFacade;
import gusto.BL.mappers.UnitMapper;
import gusto.BL.models.UnitModel;
import gusto.COMMON.utils.error_message_formatter.ErrorMessageFormatter;
import gusto.COMMON.utils.logger.interfaces.Logger;
import gusto.DAL.entities.UnitEntity;
import gusto.DAL.repository.interfaces.UnitRepository;
import gusto.DAL.unit_of_work.exceptions.UnitOfWorkException;
import gusto.DAL.unit_of_work.factories.interfaces.UnitOfWorkFactory;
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
        final String userErrorMessage = "Error deleting Unit";

        try (var unitOfWork = unitOfWorkFactory.Create()) {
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
        try (var unitOfWork = unitOfWorkFactory.Create()) {
            var unitRepository = unitOfWork.getRepository(UnitRepository.class);
            Result<UnitEntity, String> unitEntityResult = unitRepository.getById(id);
            if (unitEntityResult instanceof Result.Success<UnitEntity, String> success) {
                return new Result.Success<>(unitMapper.toModel(success.result()));
            } else if (unitEntityResult instanceof Result.Error<UnitEntity, String> error) {
                logger.logError(ErrorMessageFormatter.formatError(String.format("Error retrieving Unit with ID %d: %s", id, error.error())));
                return new Result.Error<>(String.format("Error retrieving Unit with ID %d: %s", id, error.error()));
            }
            logger.logError(ErrorMessageFormatter.formatError(String.format("Unexpected result type for ID %d", id)));
            return new Result.Error<>(String.format("Unexpected result type for ID %d", id));
        } catch (UnitOfWorkException e) {
            logger.logError(ErrorMessageFormatter.formatError(String.format("Error creating UnitOfWork: %s", e.getMessage())));
            return new Result.Error<>(String.format("Error creating UnitOfWork: %s", e.getMessage()));
        } catch (Exception e) {
            logger.logError(ErrorMessageFormatter.formatError(String.format("Error getting Unit with ID %d: %s", id, e.getMessage())));
            return new Result.Error<>(String.format("Error getting Unit with ID %d: %s", id, e.getMessage()));
        }
    }

    @Override
    public Result<List<UnitModel>, String> getAll() {
        try (var unitOfWork = unitOfWorkFactory.Create()) {
            var unitRepository = unitOfWork.getRepository(UnitRepository.class);
            Result<List<UnitEntity>, String> unitEntityResult = unitRepository.getAll();

            if (unitEntityResult instanceof Result.Success<List<UnitEntity>, String> success) {
                return new Result.Success<>(unitMapper.toModelList(success.result()));
            } else if (unitEntityResult instanceof Result.Error<List<UnitEntity>, String> error) {
                logger.logError(ErrorMessageFormatter.formatError(String.format("Error retrieving Unit list: %s", error.error())));
                return new Result.Error<>(String.format("Error retrieving Unit list: %s", error.error()));
            }
            logger.logError(ErrorMessageFormatter.formatError("Unexpected result type"));
            return new Result.Error<>("Unexpected result type");
        } catch (UnitOfWorkException e) {
            logger.logError(ErrorMessageFormatter.formatError(String.format("Error creating UnitOfWork: %s", e.getMessage())));
            return new Result.Error<>(String.format("Error creating UnitOfWork: %s", e.getMessage()));
        } catch (Exception e) {
            logger.logError(ErrorMessageFormatter.formatError(String.format("Error retrieving Unit list: %s", e.getMessage())));
            return new Result.Error<>(String.format("Error retrieving Unit list: %s", e.getMessage()));
        }
    }

    @Override
    public Result<UnitModel, List<String>> save(UnitModel model) {
        Result<Boolean, List<String>> validationResult = validate(model);

        if (validationResult instanceof Result.Error<Boolean, List<String>> error) {
            return new Result.Error<>(error.error());
        }

        try (var unitOfWork = unitOfWorkFactory.Create()) {
            var unitRepository = unitOfWork.getRepository(UnitRepository.class);
            UnitEntity unitEntity = unitMapper.toEntity(model);
            var saveResult = unitRepository.add(unitEntity);
            if (saveResult instanceof Result.Success<UnitEntity, String> success) {
                unitOfWork.commit();
                return new Result.Success<>(unitMapper.toModel(success.result()));
            } else if (saveResult instanceof Result.Error<UnitEntity, String> error) {
                logger.logError(ErrorMessageFormatter.formatError(String.format("Error saving unit: %s", error.error())));
                return new Result.Error<>(List.of(String.format("Error saving unit: %s", error.error())));
            }
            logger.logError(ErrorMessageFormatter.formatError("Unexpected result type when saving unit"));
            return new Result.Error<>(List.of("Unexpected result type when saving unit"));
        } catch (UnitOfWorkException e) {
            logger.logError(ErrorMessageFormatter.formatError(String.format("Error creating UnitOfWork: %s", e.getMessage())));
            return new Result.Error<>(List.of(String.format("Error creating UnitOfWork: %s", e.getMessage())));
        } catch (Exception e) {
            logger.logError(ErrorMessageFormatter.formatError(String.format("Error saving unit: %s", e.getMessage())));
            return new Result.Error<>(List.of(String.format("Error saving unit: %s", e.getMessage())));
        }
    }

    @Override
    public Result<UnitModel, List<String>> update(UnitModel model) {
        Result<Boolean, List<String>> validationResult = validate(model);

        if (validationResult instanceof Result.Error<Boolean, List<String>> error) {
            return new Result.Error<>(error.error());
        }

        try (var unitOfWork = unitOfWorkFactory.Create()) {
            var unitRepository = unitOfWork.getRepository(UnitRepository.class);
            Result<UnitEntity, String> unitEntityResult = unitRepository.getById(model.id());

            if (unitEntityResult instanceof Result.Success<UnitEntity, String> success) {
                Result<UnitEntity, String> updateResult = unitRepository.update(unitMapper.toEntity(model));
                if (updateResult instanceof Result.Success<UnitEntity, String> updatedSuccess) {
                    unitOfWork.commit();
                    return new Result.Success<>(unitMapper.toModel(updatedSuccess.result()));
                } else if (updateResult instanceof Result.Error<UnitEntity, String> updateError) {
                    logger.logError(ErrorMessageFormatter.formatError(String.format("Error updating unit: %s", updateError.error())));
                    return new Result.Error<>(List.of(String.format("Error updating unit: %s", updateError.error())));
                }
                logger.logError(ErrorMessageFormatter.formatError("Unexpected result type when updating unit"));
                return new Result.Error<>(List.of("Unexpected result type when updating unit"));
            } else if (unitEntityResult instanceof Result.Error<UnitEntity, String> error) {
                logger.logError(ErrorMessageFormatter.formatError(String.format("Error retrieving Unit with ID %d: %s", model.id(), error.error())));
                return new Result.Error<>(List.of(String.format("Error retrieving Unit with ID %d: %s", model.id(), error.error())));
            }
            logger.logError(ErrorMessageFormatter.formatError(String.format("Unexpected result type for ID %d", model.id())));
            return new Result.Error<>(List.of(String.format("Unexpected result type for ID %d", model.id())));
        } catch (UnitOfWorkException e) {
            logger.logError(ErrorMessageFormatter.formatError(String.format("Error creating UnitOfWork: %s", e.getMessage())));
            return new Result.Error<>(List.of(String.format("Error creating UnitOfWork: %s", e.getMessage())));
        } catch (Exception e) {
            logger.logError(ErrorMessageFormatter.formatError(String.format("Error updating unit: %s", e.getMessage())));
            return new Result.Error<>(List.of(String.format("Error updating unit: %s", e.getMessage())));
        }
    }
}
