package gusto.business.facades;

import com.github.sviperll.result4j.Result;
import gusto.business.facades.interfaces.ICategoryFacade;
import gusto.business.mappers.CategoryMapper;
import gusto.business.models.CategoryModel;
import gusto.common.utils.error_message_formatter.ErrorMessageFormatter;
import gusto.common.utils.logger.interfaces.Logger;
import gusto.persistence.entities.CategoryEntity;
import gusto.persistence.entities.RecipeEntity;
import gusto.persistence.repository.interfaces.CategoryRepository;
import gusto.persistence.repository.interfaces.RecipeRepository;
import gusto.persistence.unit_of_work.exceptions.UnitOfWorkException;
import gusto.persistence.unit_of_work.factories.interfaces.UnitOfWorkFactory;
import gusto.persistence.unit_of_work.interfaces.UnitOfWork;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class CategoryFacade extends FacadeBase implements ICategoryFacade {

    private final CategoryMapper categoryMapper;

    @Autowired
    public CategoryFacade(UnitOfWorkFactory unitOfWorkFactory, Logger logger) {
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
            if (!(categoryDeleteResult instanceof Result.Success<Void, String>)) {
                return logAndReturnError(
                        ErrorMessageFormatter.formatError(String.format("Error deleting Category with ID %d: %s", id, ((Result.Error<Void, String>) categoryDeleteResult).error())),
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
                    ErrorMessageFormatter.formatError(String.format("Error deleting Category with ID %d: %s", id, e.getMessage())),
                    userErrorMessage);
        }
    }

    @Override
    public Result<CategoryModel, String> get(int id) {
        final var userErrorMessage = "Error getting Category";

        try (var unitOfWork = unitOfWorkFactory.Create()) {
            var categoryRepository = unitOfWork.getRepository(CategoryRepository.class);
            var categoryEntityResult = categoryRepository.getById(id);
            if (!(categoryEntityResult instanceof Result.Success<CategoryEntity, String> success)) {
                return logAndReturnError(
                        ErrorMessageFormatter.formatError(String.format("Error retrieving Category with ID %d: %s", id, ((Result.Error<CategoryEntity, String>) categoryEntityResult).error())),
                        userErrorMessage
                );
            }
            return new Result.Success<>(categoryMapper.toModel(success.result()));
        } catch (UnitOfWorkException e) {
            return logAndReturnError(
                    ErrorMessageFormatter.formatError(String.format("Error creating UnitOfWork: %s", e.getMessage())),
                    userErrorMessage
            );
        } catch (Exception e) {
            return logAndReturnError(
                    ErrorMessageFormatter.formatError(String.format("Error getting Category with ID %d: %s", id, e.getMessage())),
                    userErrorMessage
            );
        }
    }

    @Override
    public Result<List<CategoryModel>, String> getAll() {
        final var userErrorMessage = "Error getting Categories";

        try (var unitOfWork = unitOfWorkFactory.Create()) {
            var categoryRepository = unitOfWork.getRepository(CategoryRepository.class);
            var categoryEntityResult = categoryRepository.getAll();
            if (!(categoryEntityResult instanceof Result.Success<List<CategoryEntity>, String> result)) {
                return logAndReturnError(
                        ErrorMessageFormatter.formatError(String.format("Error retrieving Category list: %s", ((Result.Error<List<CategoryEntity>, String>) categoryEntityResult).error())),
                        userErrorMessage
                );
            }
            return new Result.Success<>(categoryMapper.toModelList(result.result()));
        } catch (UnitOfWorkException e) {
            return logAndReturnError(
                    ErrorMessageFormatter.formatError(String.format("Error creating UnitOfWork: %s", e.getMessage())),
                    userErrorMessage
            );
        } catch (Exception e) {
            return logAndReturnError(
                    ErrorMessageFormatter.formatError(String.format("Error retrieving Category list: %s", e.getMessage())),
                    userErrorMessage
            );
        }
    }

    @Override
    public Result<CategoryModel, String> getByName(String name) {
        final var userErrorMessage = "Error getting Category by name";

        try (var unitOfWork = unitOfWorkFactory.Create()) {
            var categoryRepository = unitOfWork.getRepository(CategoryRepository.class);
            var categoryEntityResult = categoryRepository.getByName(name);

            if (!(categoryEntityResult instanceof Result.Success<CategoryEntity, String> success)) {
                return logAndReturnError(
                        ErrorMessageFormatter.formatError(
                                String.format("Error retrieving Category with name '%s': %s",
                                        name, ((Result.Error<CategoryEntity, String>) categoryEntityResult).error())
                        ),
                        userErrorMessage
                );
            }

            return new Result.Success<>(categoryMapper.toModel(success.result()));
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
                            String.format("Error getting Category with name '%s': %s",
                                    name, e.getMessage())
                    ),
                    userErrorMessage
            );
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

            if (!(saveResult instanceof Result.Success<CategoryEntity, String> result)) {
                return logAndReturnErrors(
                        ErrorMessageFormatter.formatError(String.format("Error saving category: %s", ((Result.Error<CategoryEntity, String>) saveResult).error())),
                        userErrorMessage
                );
            }
            unitOfWork.commit();
            return new Result.Success<>(categoryMapper.toModel(result.result()));
        } catch (UnitOfWorkException e) {
            return logAndReturnErrors(
                    ErrorMessageFormatter.formatError(String.format("Error creating UnitOfWork: %s", e.getMessage())),
                    userErrorMessage
            );
        } catch (Exception e) {
            return logAndReturnErrors(
                    ErrorMessageFormatter.formatError(String.format("Error saving category: %s", e.getMessage())),
                    userErrorMessage
            );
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

            if (!(getByIdResult instanceof Result.Success<CategoryEntity, String>)) {
                return logAndReturnErrors(
                        ErrorMessageFormatter.formatError(String.format("Error retrieving Category with ID %d: %s", model.id(), ((Result.Error<CategoryEntity, String>) getByIdResult).error())),
                        userErrorMessage
                );
            }

            var updateResult = categoryRepository.update(categoryMapper.toEntity(model));
            if (!(updateResult instanceof Result.Success<CategoryEntity, String> updateResultInstance)) {
                return logAndReturnErrors(
                        ErrorMessageFormatter.formatError(String.format("Error updating category: %s", ((Result.Error<CategoryEntity, String>) updateResult).error())),
                        userErrorMessage
                );
            }

            unitOfWork.commit();
            return new Result.Success<>(categoryMapper.toModel(updateResultInstance.result()));

        } catch (UnitOfWorkException e) {
            return logAndReturnErrors(
                    ErrorMessageFormatter.formatError(String.format("Error creating UnitOfWork: %s", e.getMessage())),
                    userErrorMessage
            );
        } catch (Exception e) {
            return logAndReturnErrors(
                    ErrorMessageFormatter.formatError(String.format("Error updating category: %s", e.getMessage())),
                    userErrorMessage
            );
        }
    }

    private Result<Void, String> guardIfCategoryUsedInRecipes(UnitOfWork unitOfWork, int categoryId) {
        var recipeRepository = unitOfWork.getRepository(RecipeRepository.class);

        var categoryRecipesResult = recipeRepository.getAllByCategoryId(categoryId);

        if (!(categoryRecipesResult instanceof Result.Success<List<RecipeEntity>, String> successResult)) {
            final var userErrorMessage = "Error getting Category";
            return logAndReturnError(
                    ErrorMessageFormatter.formatError(String.format("Error retrieving recipes for Category with ID %d: %s",
                            categoryId, ((Result.Error<List<RecipeEntity>, String>) categoryRecipesResult).error())),
                    userErrorMessage);
        }

        if (!successResult.result().isEmpty()) {
            final var userErrorMessageCategoryUsedInRecipes = "Error deleting Category - it is assigned to recipes";
            return logAndReturnError(
                    ErrorMessageFormatter.formatError(String.format("Cannot delete Category with ID %d because it is used in existing recipes.",
                            categoryId)),
                    userErrorMessageCategoryUsedInRecipes);
        }

        return Result.success(null);
    }

    private Result<Void, String> guardIfCategoryNameAlreadyUsed(CategoryRepository categoryRepository, String categoryName, int categoryId) {
        var categoryFetchByNameResult = categoryRepository.getByName(categoryName);

        if (categoryFetchByNameResult instanceof Result.Success<CategoryEntity, String> categoryWithIdenticalNameExists) {
            final var userErrorMessage = String.format("Category with name %s exists", categoryName);

            if (categoryWithIdenticalNameExists.result().id() != categoryId) {
                return logAndReturnError(
                        ErrorMessageFormatter.formatError(String.format("Category with name %s exists", categoryName)),
                        userErrorMessage);
            }
        }

        return Result.success(null);
    }
}
