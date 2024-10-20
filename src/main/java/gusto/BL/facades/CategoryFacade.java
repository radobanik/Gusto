package gusto.BL.facades;

import gusto.BL.facades.interfaces.ICategoryFacade;
import gusto.BL.mappers.CategoryMapper;
import gusto.BL.models.CategoryModel;
import gusto.DAL.database.interfaces.DbContext;
import gusto.DAL.entity.CategoryEntity;
import gusto.DAL.repository.CategoryRepositoryImpl;
import gusto.DAL.repository.interfaces.CategoryRepository;

import java.util.List;

public class CategoryFacade  implements ICategoryFacade {  //extends FacadeBase<CategoryModel, CategoryModel>

    private final CategoryMapper category_mapper;

    private final CategoryRepositoryImpl category_repository;

    private final DbContext dbContext;

    public CategoryFacade(DbContext dbContext) {
        this.dbContext = dbContext;
        category_mapper = CategoryMapper.INSTANCE;
        category_repository = new CategoryRepositoryImpl(dbContext);
    }

    @Override
    public void delete(int id) {
        category_repository.delete(id);
    }

    @Override
    public CategoryModel get(int id) {
       return category_mapper.toModel(category_repository.getById(id));
    }

    @Override
    public List<CategoryModel> getAll() {
        return category_mapper.toModelList(category_repository.getAll());
    }

    @Override
    public CategoryModel save(CategoryModel model) {

        category_repository.add(category_mapper.toEntity(model));

        return model; //todo - nutné vraciať model
    }

    public List<CategoryModel> getByColor(String color){
        return category_mapper.toModelList(category_repository.getByColor(color));
    }

    public List<CategoryModel> getByName(String name){
        return category_mapper.toModelList(category_repository.getByName(name));
    }
}
