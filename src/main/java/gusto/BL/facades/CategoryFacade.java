package gusto.BL.facades;

import com.github.sviperll.result4j.Result;
import gusto.BL.facades.interfaces.ICategoryFacade;
import gusto.BL.mappers.CategoryMapper;
import gusto.BL.models.CategoryModel;
import gusto.COMMON.utils.error_message_formatter.ErrorMessageFormatter;
import gusto.COMMON.utils.logger.interfaces.Logger;
import gusto.DAL.entities.CategoryEntity;
import gusto.DAL.repository.interfaces.CategoryRepository;
import gusto.DAL.unit_of_work.exceptions.UnitOfWorkException;
import gusto.DAL.unit_of_work.factories.interfaces.UnitOfWorkFactory;

import java.util.ArrayList;
import java.util.List;

public class CategoryFacade extends FacadeBase implements ICategoryFacade {

    private final CategoryMapper categoryMapper;

    private final UnitOfWorkFactory unitOfWorkFactory;

    public CategoryFacade(UnitOfWorkFactory unitOfWorkFactory, Logger logger) {
        super(logger);

        categoryMapper = CategoryMapper.INSTANCE;

        this.unitOfWorkFactory = unitOfWorkFactory;
    }

    @Override
    public void delete(int id) {
        try (var unitOfWork = unitOfWorkFactory.Create()) {
            var category_repository = unitOfWork.getRepository(CategoryRepository.class);
            category_repository.delete(id);
            unitOfWork.commit();
        } catch (UnitOfWorkException e) {
            logger.logError(ErrorMessageFormatter.formatError(String.format("Error creating UnitOfWork: %s", e.getMessage())));
        } catch (Exception e) {
            logger.logError(ErrorMessageFormatter.formatError(String.format("Error deleting Category with ID %d: %s", id, e.getMessage())));
        }
    }

    @Override
    public CategoryModel get(int id) {
        try (var unitOfWork = unitOfWorkFactory.Create()) {
            var category_repository = unitOfWork.getRepository(CategoryRepository.class);
            Result<CategoryEntity, String> categoryEntityResult = category_repository.getById(id);
            if (categoryEntityResult instanceof Result.Success<CategoryEntity, String> success) {
                return categoryMapper.toModel(success.result());
            } else if (categoryEntityResult instanceof Result.Error<CategoryEntity, String> error) {
                logger.logError(ErrorMessageFormatter.formatError(String.format("Error retrieving Category with ID %d: %s", id, error.error())));
                return null;
            }
            logger.logError(ErrorMessageFormatter.formatError(String.format("Unexpected result type for ID %d", id)));
        } catch (UnitOfWorkException e) {
            logger.logError(ErrorMessageFormatter.formatError(String.format("Error creating UnitOfWork: %s", e.getMessage())));
        } catch (Exception e) {
            logger.logError(ErrorMessageFormatter.formatError(String.format("Error getting Category with ID %d: %s", id, e.getMessage())));
        }
        return null;
    }

    @Override
    public List<CategoryModel> getAll() {
        try (var unitOfWork = unitOfWorkFactory.Create()) {
            var category_repository = unitOfWork.getRepository(CategoryRepository.class);
            Result<List<CategoryEntity>, String> categoryEntityResult = category_repository.getAll();

            if (categoryEntityResult instanceof Result.Success<List<CategoryEntity>, String> success) {
                return categoryMapper.toModelList(success.result());
            } else if (categoryEntityResult instanceof Result.Error<List<CategoryEntity>, String> error) {
                logger.logError(ErrorMessageFormatter.formatError(String.format("Error retrieving Category list: %s", error.error())));
                return new ArrayList<>();
            }
            logger.logError(ErrorMessageFormatter.formatError("Unexpected result type"));
        } catch (UnitOfWorkException e) {
            logger.logError(ErrorMessageFormatter.formatError(String.format("Error creating UnitOfWork: %s", e.getMessage())));
        } catch (Exception e) {
            logger.logError(ErrorMessageFormatter.formatError(String.format("Error retrieving Category list: %s", e.getMessage())));
        }
        return new ArrayList<>();
    }

    @Override
    public CategoryModel save(CategoryModel model) {
        Result<Boolean, List<String>> validationResult = validate(model);

        if (validationResult instanceof Result.Error<Boolean, List<String>>) {
            return null;
        }

        try (var unitOfWork = unitOfWorkFactory.Create()) {
            var categoryRepository = unitOfWork.getRepository(CategoryRepository.class);
            CategoryEntity categoryEntity = categoryMapper.toEntity(model);
            var saveResult = categoryRepository.add(categoryEntity);
            if (saveResult instanceof Result.Success<CategoryEntity, String> success) {
                unitOfWork.commit();
                return categoryMapper.toModel(success.result());
            } else if (saveResult instanceof Result.Error<CategoryEntity, String> error) {
                logger.logError(ErrorMessageFormatter.formatError(String.format("Error saving category: %s", error.error())));
                return null;
            }
            logger.logError(ErrorMessageFormatter.formatError("Unexpected result type when saving category"));
        } catch (UnitOfWorkException e) {
            logger.logError(ErrorMessageFormatter.formatError(String.format("Error creating UnitOfWork: %s", e.getMessage())));
        } catch (Exception e) {
            logger.logError(ErrorMessageFormatter.formatError(String.format("Error saving category: %s", e.getMessage())));
        }
        return null;
    }

    @Override
    public CategoryModel update(CategoryModel model) {
        Result<Boolean, List<String>> validationResult = validate(model);

        if (validationResult instanceof Result.Error<Boolean, List<String>>) {
            return null;
        }

        try (var unitOfWork = unitOfWorkFactory.Create()) {
            var categoryRepository = unitOfWork.getRepository(CategoryRepository.class);

            Result<CategoryEntity, String> categoryEntityResult = categoryRepository.getById(model.id());

            if (categoryEntityResult instanceof Result.Success<CategoryEntity, String>) {
                Result<CategoryEntity, String> updateResult = categoryRepository.update(categoryMapper.toEntity(model));
                if (updateResult instanceof Result.Success<CategoryEntity, String> updatedSuccess) {
                    unitOfWork.commit();
                    return categoryMapper.toModel(updatedSuccess.result());
                } else if (updateResult instanceof Result.Error<CategoryEntity, String> updateError) {
                    logger.logError(ErrorMessageFormatter.formatError(String.format("Error updating category: %s", updateError.error())));
                    return null;
                }
                logger.logError(ErrorMessageFormatter.formatError("Unexpected result type when updating category"));
            } else if (categoryEntityResult instanceof Result.Error<CategoryEntity, String> error) {
                logger.logError(ErrorMessageFormatter.formatError(String.format("Error retrieving Category with ID %d: %s", model.id(), error.error())));
                return null;
            }
            logger.logError(ErrorMessageFormatter.formatError(String.format("Unexpected result type for ID %d", model.id())));
        } catch (UnitOfWorkException e) {
            logger.logError(ErrorMessageFormatter.formatError(String.format("Error creating UnitOfWork: %s", e.getMessage())));
        } catch (Exception e) {
            logger.logError(ErrorMessageFormatter.formatError(String.format("Error updating category: %s", e.getMessage())));
        }
        return null;
    }
}
