package gusto.business.facades;

import com.github.sviperll.result4j.Result;
import gusto.business.mappers.IngredientMapper;
import gusto.business.models.IngredientModel;
import gusto.common.utils.Error;
import gusto.common.utils.logger.interfaces.Logger;
import gusto.persistence.entities.IngredientEntity;
import gusto.persistence.entities.RecipeIngredientEntity;
import gusto.persistence.repository.interfaces.IngredientRepository;
import gusto.persistence.repository.interfaces.RecipeIngredientRepository;
import gusto.persistence.unitofwork.factories.interfaces.UnitOfWorkFactory;
import gusto.persistence.unitofwork.interfaces.UnitOfWork;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class IngredientFacadeImpl extends FacadeBaseImpl implements gusto.business.facades.interfaces.IngredientFacade {

    private final IngredientMapper ingredientMapper;

    @Autowired
    public IngredientFacadeImpl(UnitOfWorkFactory unitOfWorkFactory, Logger logger) {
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
            if (!(ingredientDeleteResult instanceof Result.Success<Void, Error>)) {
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
    public Result<IngredientModel, String> get(int id) {
        final var userErrorMessage = "Error getting Ingredient";

        try (var unitOfWork = unitOfWorkFactory.Create()) {
            var ingredientRepository = unitOfWork.getRepository(IngredientRepository.class);
            var ingredientEntityResult = ingredientRepository.getById(id);

            if (!(ingredientEntityResult instanceof Result.Success<IngredientEntity, Error> success)) {
                return new Result.Error<>(userErrorMessage);
            }
            return new Result.Success<>(ingredientMapper.toModel(success.result()));
        } catch (Exception e) {
            return logAndReturnError(
                    new Error(e),
                    userErrorMessage);
        }
    }

    @Override
    public Result<IngredientModel, String> getByName(String name) {
        final var userErrorMessage = "Error getting Ingredient by name";

        try (var unitOfWork = unitOfWorkFactory.Create()) {
            var ingredientRepository = unitOfWork.getRepository(IngredientRepository.class);
            var ingredientEntityResult = ingredientRepository.getByName(name);

            if (!(ingredientEntityResult instanceof Result.Success<IngredientEntity, Error> success)) {
                return new Result.Error<>(userErrorMessage);
            }

            return new Result.Success<>(ingredientMapper.toModel(success.result()));
        } catch (Exception e) {
            return logAndReturnError(
                    new Error(e),
                    userErrorMessage);
        }
    }

    @Override
    public Result<List<IngredientModel>, String> getAll() {
        final var userErrorMessage = "Error getting Ingredients";

        try (var unitOfWork = unitOfWorkFactory.Create()) {
            var ingredientRepository = unitOfWork.getRepository(IngredientRepository.class);
            var ingredientEntityResult = ingredientRepository.getAll();
            if (!(ingredientEntityResult instanceof Result.Success<List<IngredientEntity>, Error> result)) {
                return new Result.Error<>(userErrorMessage);
            }
            return new Result.Success<>(ingredientMapper.toModelList(result.result()));
        } catch (Exception e) {
            return logAndReturnError(
                    new Error(e),
                    userErrorMessage);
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

            if (!(saveResult instanceof Result.Success<IngredientEntity, Error> result)) {
                return new Result.Error<>(List.of(userErrorMessage));
            }
            unitOfWork.commit();
            return new Result.Success<>(ingredientMapper.toModel(result.result()));
        } catch (Exception e) {
            return logAndReturnErrors(
                    new Error(e),
                    userErrorMessage);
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

            if (!(getByIdResult instanceof Result.Success<IngredientEntity, Error>)) {
                return new Result.Error<>(List.of(userErrorMessage));
            }

            var updateResult = ingredientRepository.update(ingredientMapper.toEntity(model));
            if (!(updateResult instanceof Result.Success<IngredientEntity, Error> updateResultInstance)) {
                return new Result.Error<>(List.of(userErrorMessage));
            }

            unitOfWork.commit();
            return new Result.Success<>(ingredientMapper.toModel(updateResultInstance.result()));

        } catch (Exception e) {
            return logAndReturnErrors(
                    new Error(e),
                    userErrorMessage);
        }
    }

    private Result<Void, String> guardIfIngredientUsedInRecipes(UnitOfWork unitOfWork, int ingredientId) {
        var recipeRepository = unitOfWork.getRepository(RecipeIngredientRepository.class);
        var recipeIngredientsResult = recipeRepository.getByIngredientId(ingredientId);

        if (!(recipeIngredientsResult instanceof Result.Success<List<RecipeIngredientEntity>, Error> successResult)) {
            final var userErrorMessage = "Error getting Ingredient";
            return new Result.Error<>(userErrorMessage);
        }

        if (!successResult.result().isEmpty()) {
            final var userErrorMessageIngredientUsedInRecipes = "Error deleting Ingredient - it is assigned to recipes";
            return new Result.Error<>(userErrorMessageIngredientUsedInRecipes);
        }

        return Result.success(null);
    }

    private Result<Void, String> guardIfIngredientNameAlreadyUsed(IngredientRepository ingredientRepository, String ingredientName, int ingredientId) {
        var ingredientFetchByNameResult = ingredientRepository.getByName(ingredientName);

        if (ingredientFetchByNameResult instanceof Result.Success<IngredientEntity, Error> ingredientWithIdenticalNameExists) {
            final var userErrorMessage = String.format("Ingredient with name %s exists", ingredientName);

            if (ingredientWithIdenticalNameExists.result().id() != ingredientId) {
                return new Result.Error<>(userErrorMessage);
            }
        }

        return Result.success(null);
    }
}
