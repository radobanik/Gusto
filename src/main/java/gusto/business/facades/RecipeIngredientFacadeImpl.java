package gusto.business.facades;

import com.github.sviperll.result4j.Result;
import gusto.business.mappers.RecipeIngredientMapper;
import gusto.business.models.RecipeIngredientModel;
import gusto.common.utils.Error;
import gusto.common.utils.logger.interfaces.Logger;
import gusto.persistence.entities.IngredientEntity;
import gusto.persistence.entities.RecipeEntity;
import gusto.persistence.entities.RecipeIngredientEntity;
import gusto.persistence.entities.UnitEntity;
import gusto.persistence.repository.interfaces.IngredientRepository;
import gusto.persistence.repository.interfaces.RecipeIngredientRepository;
import gusto.persistence.repository.interfaces.RecipeRepository;
import gusto.persistence.repository.interfaces.UnitRepository;
import gusto.persistence.unitofwork.factories.interfaces.UnitOfWorkFactory;
import gusto.persistence.unitofwork.interfaces.UnitOfWork;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class RecipeIngredientFacadeImpl extends FacadeBaseImpl implements gusto.business.facades.interfaces.RecipeIngredientFacade {

    private final RecipeIngredientMapper recipeIngredientMapper;

    @Autowired
    public RecipeIngredientFacadeImpl(UnitOfWorkFactory unitOfWorkFactory, Logger logger) {
        super(unitOfWorkFactory, logger);
        recipeIngredientMapper = RecipeIngredientMapper.INSTANCE;
    }

    @Override
    public Result<Void, String> delete(int id) {
        final var userErrorMessage = "Error deleting ingredient from recipe";

        try (var unitOfWork = unitOfWorkFactory.Create()) {
            var recipeIngredientRepository = unitOfWork.getRepository(RecipeIngredientRepository.class);
            var recipeIngredientDeleteResult = recipeIngredientRepository.delete(id);
            if (!(recipeIngredientDeleteResult instanceof Result.Success<Void, Error>)) {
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
    public Result<RecipeIngredientModel, String> get(int id) {
        final var userErrorMessage = "Error getting ingredient of recipe";

        try (var unitOfWork = unitOfWorkFactory.Create()) {
            var recipeIngredientRepository = unitOfWork.getRepository(RecipeIngredientRepository.class);
            var recipeIngredientResult = recipeIngredientRepository.getById(id);
            if (!(recipeIngredientResult instanceof Result.Success<RecipeIngredientEntity, Error> success)) {
                return new Result.Error<>(userErrorMessage);
            }
            var filledRecipeIngredientEntity = fillRecipeIngredientEntityWithAllData(unitOfWork, success.result());

            return new Result.Success<>(recipeIngredientMapper.toModel(filledRecipeIngredientEntity));
        } catch (Exception e) {
            return logAndReturnError(
                    new Error(e),
                    userErrorMessage);
        }
    }

    @Override
    public Result<List<RecipeIngredientModel>, String> getAll() {
        final var userErrorMessage = "Error getting ingredients of recipes";

        try (var unitOfWork = unitOfWorkFactory.Create()) {
            var recipeIngredientRepository = unitOfWork.getRepository(RecipeIngredientRepository.class);
            var recipeIngredientEntityResult = recipeIngredientRepository.getAll();
            if (!(recipeIngredientEntityResult instanceof Result.Success<List<RecipeIngredientEntity>, Error> result)) {
                return new Result.Error<>(userErrorMessage);
            }

            List<RecipeIngredientEntity> filled = new ArrayList<>();
            result.result().forEach(x -> filled.add(fillRecipeIngredientEntityWithAllData(unitOfWork, x)));

            return new Result.Success<>(recipeIngredientMapper.toModelList(filled));
        } catch (Exception e) {
            return logAndReturnError(
                    new Error(e),
                    userErrorMessage);
        }
    }

    @Override
    public Result<RecipeIngredientModel, List<String>> save(RecipeIngredientModel model) {
        final var userErrorMessage = "Error adding ingredient of recipe";

        var validationResult = validate(model);

        if (validationResult instanceof Result.Error<Boolean, List<String>> error) {
            return new Result.Error<>(error.error());
        }

        try (var unitOfWork = unitOfWorkFactory.Create()) {
            var recipeIngredientRepository = unitOfWork.getRepository(RecipeIngredientRepository.class);
            var recipeIngredientEntity = recipeIngredientMapper.toEntity(model);
            var saveResult = recipeIngredientRepository.add(recipeIngredientEntity);
            if (!(saveResult instanceof Result.Success<RecipeIngredientEntity, Error> result)) {
                return new Result.Error<>(List.of(userErrorMessage));
            }

            var filledRecipeIngredientEntity = fillRecipeIngredientEntityWithAllData(unitOfWork, result.result());

            unitOfWork.commit();
            return new Result.Success<>(recipeIngredientMapper.toModel(filledRecipeIngredientEntity));
        } catch (Exception e) {
            return logAndReturnErrors(
                    new Error(e),
                    userErrorMessage);
        }
    }

    @Override
    public Result<RecipeIngredientModel, List<String>> update(RecipeIngredientModel model) {
        final var userErrorMessage = "Error updating ingredient of recipe";

        var validationResult = validate(model);

        if (validationResult instanceof Result.Error<Boolean, List<String>> error) {
            return new Result.Error<>(error.error());
        }

        try (var unitOfWork = unitOfWorkFactory.Create()) {
            var recipeIngredientRepository = unitOfWork.getRepository(RecipeIngredientRepository.class);
            var getByIdResult = recipeIngredientRepository.getById(model.id());

            if (!(getByIdResult instanceof Result.Success<RecipeIngredientEntity, Error>)) {
                return new Result.Error<>(List.of(userErrorMessage));
            }

            var updateResult = recipeIngredientRepository.update(recipeIngredientMapper.toEntity(model));
            if (!(updateResult instanceof Result.Success<RecipeIngredientEntity, Error> updateResultInstance)) {
                return new Result.Error<>(List.of(userErrorMessage));
            }

            var filledRecipeIngredientEntity = fillRecipeIngredientEntityWithAllData(unitOfWork, updateResultInstance.result());

            unitOfWork.commit();
            return new Result.Success<>(recipeIngredientMapper.toModel(filledRecipeIngredientEntity));

        } catch (Exception e) {
            return logAndReturnErrors(
                    new Error(e),
                    userErrorMessage);
        }
    }

    private RecipeIngredientEntity fillRecipeIngredientEntityWithAllData(UnitOfWork unitOfWork, RecipeIngredientEntity recipeIngredientEntity) {
        var recipeRepository = unitOfWork.getRepository(RecipeRepository.class);
        var ingredientRepository = unitOfWork.getRepository(IngredientRepository.class);
        var unitRepository = unitOfWork.getRepository(UnitRepository.class);

        return new RecipeIngredientEntity(
                recipeIngredientEntity.id(),
                (ingredientRepository.getById(recipeIngredientEntity.ingredientId()) instanceof Result.Success<IngredientEntity, Error> ingredientSuccessResult)
                        ? ingredientSuccessResult.result()
                        : null,
                recipeIngredientEntity.ingredientId(),
                (recipeRepository.getById(recipeIngredientEntity.recipeId()) instanceof Result.Success<RecipeEntity, Error> recipeSuccessResult)
                        ? recipeSuccessResult.result()
                        : null,
                recipeIngredientEntity.recipeId(),
                recipeIngredientEntity.quantity(),
                (unitRepository.getById(recipeIngredientEntity.unitId()) instanceof Result.Success<UnitEntity, Error> unitSuccessResult)
                        ? unitSuccessResult.result()
                        : null,
                recipeIngredientEntity.unitId()
        );
    }
}
