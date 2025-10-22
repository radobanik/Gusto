package gusto.business.facades;

import com.github.sviperll.result4j.Result;
import gusto.business.mappers.UnitMapper;
import gusto.business.models.UnitModel;
import gusto.common.utils.Error;
import gusto.common.utils.logger.interfaces.Logger;
import gusto.persistence.entities.RecipeIngredientEntity;
import gusto.persistence.entities.UnitEntity;
import gusto.persistence.repository.interfaces.RecipeIngredientRepository;
import gusto.persistence.repository.interfaces.UnitRepository;
import gusto.persistence.unitofwork.factories.interfaces.UnitOfWorkFactory;
import gusto.persistence.unitofwork.interfaces.UnitOfWork;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class UnitFacadeImpl extends FacadeBaseImpl implements gusto.business.facades.interfaces.UnitFacade {

    private final UnitMapper unitMapper;

    @Autowired
    public UnitFacadeImpl(UnitOfWorkFactory unitOfWorkFactory, Logger logger) {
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

            if (!(unitDeleteResult instanceof Result.Success<Void, Error>)) {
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
    public Result<UnitModel, String> get(int id) {
        final var userErrorMessage = "Error getting Unit";

        try (var unitOfWork = unitOfWorkFactory.Create()) {
            var unitRepository = unitOfWork.getRepository(UnitRepository.class);
            var unitEntityResult = unitRepository.getById(id);
            if (!(unitEntityResult instanceof Result.Success<UnitEntity, Error> success)) {
                return new Result.Error<>(userErrorMessage);
            }
            return new Result.Success<>(unitMapper.toModel(success.result()));
        } catch (Exception e) {
            return logAndReturnError(
                    new Error(e),
                    userErrorMessage);
        }
    }

    @Override
    public Result<UnitModel, String> getByName(String name) {
        final var userErrorMessage = "Error getting Unit by name";

        try (var unitOfWork = unitOfWorkFactory.Create()) {
            var unitRepository = unitOfWork.getRepository(UnitRepository.class);
            var unitEntityResult = unitRepository.getByName(name);

            if (!(unitEntityResult instanceof Result.Success<UnitEntity, Error> success)) {
                return new Result.Error<>(userErrorMessage);
            }

            return new Result.Success<>(unitMapper.toModel(success.result()));
        } catch (Exception e) {
            return logAndReturnError(
                    new Error(e),
                    userErrorMessage);
        }
    }

    @Override
    public Result<List<UnitModel>, String> getAll() {
        final var userErrorMessage = "Error getting Units";

        try (var unitOfWork = unitOfWorkFactory.Create()) {
            var unitRepository = unitOfWork.getRepository(UnitRepository.class);
            var unitEntityResult = unitRepository.getAll();
            if (!(unitEntityResult instanceof Result.Success<List<UnitEntity>, Error> result)) {
                return new Result.Error<>(userErrorMessage);
            }
            return new Result.Success<>(unitMapper.toModelList(result.result()));
        } catch (Exception e) {
            return logAndReturnError(
                    new Error(e),
                    userErrorMessage);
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

            if (!(saveResult instanceof Result.Success<UnitEntity, Error> result)) {
                return new Result.Error<>(List.of(userErrorMessage));
            }

            unitOfWork.commit();
            return new Result.Success<>(unitMapper.toModel(result.result()));
        } catch (Exception e) {
            return logAndReturnErrors(
                    new Error(e),
                    userErrorMessage);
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

            if (!(getByIdResult instanceof Result.Success<UnitEntity, Error>)) {
                return new Result.Error<>(List.of(userErrorMessage));
            }

            var updateResult = unitRepository.update(unitMapper.toEntity(model));
            if (!(updateResult instanceof Result.Success<UnitEntity, Error> updateResultInstance)) {
                return new Result.Error<>(List.of(userErrorMessage));
            }

            unitOfWork.commit();
            return new Result.Success<>(unitMapper.toModel(updateResultInstance.result()));

        } catch (Exception e) {
            return logAndReturnErrors(
                    new Error(e),
                    userErrorMessage);
        }
    }

    private Result<Void, String> guardIfUnitUsedInRecipes(UnitOfWork unitOfWork, int unitId) {
        var recipeRepository = unitOfWork.getRepository(RecipeIngredientRepository.class);
        var recipeIngredientsResult = recipeRepository.getByUnitId(unitId);

        if (!(recipeIngredientsResult instanceof Result.Success<List<RecipeIngredientEntity>, Error> successResult)) {
            final var userErrorMessage = "Error getting Unit";
            return new Result.Error<>(userErrorMessage);
        }

        if (!successResult.result().isEmpty()) {
            final var userErrorMessageIngredientUsedInRecipes = "Error deleting Unit - it is assigned to recipes";
            return new Result.Error<>(userErrorMessageIngredientUsedInRecipes);
        }

        return Result.success(null);
    }

    private Result<Void, String> guardIfUnitNameAlreadyUsed(UnitRepository unitRepository, String unitName, int unitId) {
        var unitFetchByNameResult = unitRepository.getByName(unitName);

        if (unitFetchByNameResult instanceof Result.Success<UnitEntity, Error> unitWithIdenticalNameExists) {
            final var userErrorMessage = String.format("Unit with name %s exists", unitName);

            if (unitWithIdenticalNameExists.result().id() != unitId) {
                return new Result.Error<>(userErrorMessage);
            }
        }

        return Result.success(null);
    }
}
