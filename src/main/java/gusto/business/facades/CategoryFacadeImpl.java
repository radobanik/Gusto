package gusto.business.facades;

import com.github.sviperll.result4j.Result;
import gusto.business.mappers.CategoryMapper;
import gusto.business.models.CategoryModel;
import gusto.common.utils.Error;
import gusto.common.utils.logger.interfaces.Logger;
import gusto.persistence.entities.CategoryEntity;
import gusto.persistence.entities.RecipeEntity;
import gusto.persistence.repository.interfaces.CategoryRepository;
import gusto.persistence.repository.interfaces.RecipeRepository;
import gusto.persistence.unitofwork.factories.interfaces.UnitOfWorkFactory;
import gusto.persistence.unitofwork.interfaces.UnitOfWork;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class CategoryFacadeImpl extends FacadeBaseImpl implements gusto.business.facades.interfaces.CategoryFacade {

    private final CategoryMapper categoryMapper;

    @Autowired
    public CategoryFacadeImpl(UnitOfWorkFactory unitOfWorkFactory, Logger logger) {
        super(unitOfWorkFactory, logger);
        categoryMapper = CategoryMapper.INSTANCE;
    }

    @Override
    public Result<Void, String> delete(int id) {
        final var userErrorMessage = "Error deleting Category";

        try (var unitOfWork = unitOfWorkFactory.Create()) {
            var guardIfCategoryUsedInRecipesResult = guardIfCategoryUsedInRecipes(unitOfWork, id);
            if (!((guardIfCategoryUsedInRecipesResult instanceof Result.Success<Void, String>))) {
                return guardIfCategoryUsedInRecipesResult;
            }

            var categoryRepository = unitOfWork.getRepository(CategoryRepository.class);
            var categoryDeleteResult = categoryRepository.delete(id);
            if (!(categoryDeleteResult instanceof Result.Success<Void, Error>)) {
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
    public Result<CategoryModel, String> get(int id) {
        final var userErrorMessage = "Error getting Category";

        try (var unitOfWork = unitOfWorkFactory.Create()) {
            var categoryRepository = unitOfWork.getRepository(CategoryRepository.class);
            var categoryEntityResult = categoryRepository.getById(id);
            if (!(categoryEntityResult instanceof Result.Success<CategoryEntity, Error> success)) {
                return new Result.Error<>(userErrorMessage);
            }
            return new Result.Success<>(categoryMapper.toModel(success.result()));
        } catch (Exception e) {
            return logAndReturnError(
                    new Error(e),
                    userErrorMessage);
        }
    }

    @Override
    public Result<List<CategoryModel>, String> getAll() {
        final var userErrorMessage = "Error getting Categories";

        try (var unitOfWork = unitOfWorkFactory.Create()) {
            var categoryRepository = unitOfWork.getRepository(CategoryRepository.class);
            var categoryEntityResult = categoryRepository.getAll();
            if (!(categoryEntityResult instanceof Result.Success<List<CategoryEntity>, Error> result)) {
                return new Result.Error<>(userErrorMessage);
            }
            return new Result.Success<>(categoryMapper.toModelList(result.result()));
        } catch (Exception e) {
            return logAndReturnError(
                    new Error(e),
                    userErrorMessage);
        }
    }

    @Override
    public Result<CategoryModel, String> getByName(String name) {
        final var userErrorMessage = "Error getting Category by name";

        try (var unitOfWork = unitOfWorkFactory.Create()) {
            var categoryRepository = unitOfWork.getRepository(CategoryRepository.class);
            var categoryEntityResult = categoryRepository.getByName(name);

            if (!(categoryEntityResult instanceof Result.Success<CategoryEntity, Error> success)) {
                return new Result.Error<>(userErrorMessage);
            }

            return new Result.Success<>(categoryMapper.toModel(success.result()));
        } catch (Exception e) {
            return logAndReturnError(
                    new Error(e),
                    userErrorMessage);
        }
    }

    @Override
    public Result<CategoryModel, List<String>> save(CategoryModel model) {
        var validationResult = validate(model);

        if (validationResult instanceof Result.Error<Boolean, List<String>> error) {
            return new Result.Error<>(error.error());
        }

        var userErrorMessage = String.format("Error saving Category: %s", model.name());

        try (var unitOfWork = unitOfWorkFactory.Create()) {
            var categoryRepository = unitOfWork.getRepository(CategoryRepository.class);

            var guardIfCategoryNameAlreadyUsedResult = guardIfCategoryNameAlreadyUsed(categoryRepository, model.name(), model.id());

            if (!(guardIfCategoryNameAlreadyUsedResult instanceof Result.Success<Void, String>)) {
                return new Result.Error<>(List.of(((Result.Error<Void, String>) guardIfCategoryNameAlreadyUsedResult).error()));
            }

            var saveResult = categoryRepository.add(categoryMapper.toEntity(model));

            if (!(saveResult instanceof Result.Success<CategoryEntity, Error> result)) {
                return new Result.Error<>(List.of(userErrorMessage));
            }
            unitOfWork.commit();
            return new Result.Success<>(categoryMapper.toModel(result.result()));
        } catch (Exception e) {
            return logAndReturnErrors(
                    new Error(e),
                    userErrorMessage);
        }
    }

    @Override
    public Result<CategoryModel, List<String>> update(CategoryModel model) {
        var validationResult = validate(model);

        if (validationResult instanceof Result.Error<Boolean, List<String>> error) {
            return new Result.Error<>(error.error());
        }

        var userErrorMessage = String.format("Error updating Category: %s", model.name());

        try (var unitOfWork = unitOfWorkFactory.Create()) {
            var categoryRepository = unitOfWork.getRepository(CategoryRepository.class);

            var guardIfCategoryNameAlreadyUsedResult = guardIfCategoryNameAlreadyUsed(categoryRepository, model.name(), model.id());

            if (!(guardIfCategoryNameAlreadyUsedResult instanceof Result.Success<Void, String>)) {
                return new Result.Error<>(List.of(((Result.Error<Void, String>) guardIfCategoryNameAlreadyUsedResult).error()));
            }

            var getByIdResult = categoryRepository.getById(model.id());

            if (!(getByIdResult instanceof Result.Success<CategoryEntity, Error>)) {
                return new Result.Error<>(List.of(userErrorMessage));
            }

            var updateResult = categoryRepository.update(categoryMapper.toEntity(model));
            if (!(updateResult instanceof Result.Success<CategoryEntity, Error> updateResultInstance)) {
                return new Result.Error<>(List.of(userErrorMessage));
            }

            unitOfWork.commit();
            return new Result.Success<>(categoryMapper.toModel(updateResultInstance.result()));

        } catch (Exception e) {
            return logAndReturnErrors(
                    new Error(e),
                    userErrorMessage);
        }
    }

    private Result<Void, String> guardIfCategoryUsedInRecipes(UnitOfWork unitOfWork, int categoryId) {
        var recipeRepository = unitOfWork.getRepository(RecipeRepository.class);

        var categoryRecipesResult = recipeRepository.getAllByCategoryId(categoryId);

        if (!(categoryRecipesResult instanceof Result.Success<List<RecipeEntity>, Error> successResult)) {
            final var userErrorMessage = "Error getting Category";
            return new Result.Error<>(userErrorMessage);
        }

        if (!successResult.result().isEmpty()) {
            final var userErrorMessageCategoryUsedInRecipes = "Error deleting Category - it is assigned to recipes";
            return new Result.Error<>(userErrorMessageCategoryUsedInRecipes);
        }

        return Result.success(null);
    }

    private Result<Void, String> guardIfCategoryNameAlreadyUsed(CategoryRepository categoryRepository, String categoryName, int categoryId) {
        var categoryFetchByNameResult = categoryRepository.getByName(categoryName);

        if (categoryFetchByNameResult instanceof Result.Success<CategoryEntity, Error> categoryWithIdenticalNameExists) {
            final var userErrorMessage = String.format("Category with name %s exists", categoryName);

            if (categoryWithIdenticalNameExists.result().id() != categoryId) {
                return new Result.Error<>(userErrorMessage);
            }
        }

        return Result.success(null);
    }
}
