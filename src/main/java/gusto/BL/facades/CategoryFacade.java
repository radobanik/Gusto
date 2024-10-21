package gusto.BL.facades;

import gusto.BL.facades.interfaces.ICategoryFacade;
import gusto.BL.mappers.CategoryMapper;
import gusto.BL.models.CategoryModel;
import gusto.DAL.repository.CategoryRepositoryImpl;

import java.util.List;

public class CategoryFacade implements ICategoryFacade {  //extends FacadeBase<CategoryModel, CategoryModel>

    private final CategoryMapper categoryMapper;

    private final CategoryRepositoryImpl category_repository;

    public CategoryFacade(CategoryRepositoryImpl categoryRepository) {
        categoryMapper = CategoryMapper.INSTANCE;
        this.category_repository = categoryRepository;
    }

    @Override
    public void delete(int id) {
        category_repository.delete(id);
    }

    @Override
    public CategoryModel get(int id) {
        return categoryMapper.toModel(category_repository.getById(id));
    }

    @Override
    public List<CategoryModel> getAll() {
        return categoryMapper.toModelList(category_repository.getAll());
    }

    @Override
    public CategoryModel save(CategoryModel model) {

        category_repository.add(categoryMapper.toEntity(model));

        return model; //todo - nutné vraciať model
    }

    public List<CategoryModel> getByColor(String color) {
        return categoryMapper.toModelList(category_repository.getByColor(color));
    }

    public List<CategoryModel> getByName(String name) {
        return categoryMapper.toModelList(category_repository.getByName(name));
    }
}
