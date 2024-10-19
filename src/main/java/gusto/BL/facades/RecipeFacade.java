package gusto.BL.facades;

import gusto.BL.facades.interfaces.IRecipeFacade;
import gusto.BL.mappers.RecipeMapper;
import gusto.BL.models.RecipeDetailModel;
import gusto.BL.models.RecipeFilterModel;
import gusto.BL.models.RecipeListModel;
import gusto.DAL.database.interfaces.DbContext;
import gusto.DAL.repository.RecipeRepositoryImpl;

import java.util.ArrayList;
import java.util.List;

public class RecipeFacade implements IRecipeFacade {//extends FacadeBase<RecipeListModel, RecipeDetailModel>

    private final RecipeMapper recipe_mapper;

    private final RecipeRepositoryImpl recipe_repository;
    private final DbContext dbContext;

    public RecipeFacade(DbContext dbContext){
        this.dbContext = dbContext;
        recipe_mapper = RecipeMapper.INSTANCE;
        recipe_repository = new RecipeRepositoryImpl(dbContext);
    }

    @Override
    public void delete(int id) {
        recipe_repository.delete(id);
    }

    @Override
    public RecipeDetailModel get(int id) {
        return recipe_mapper.toDetailModel(recipe_repository.getById(id));
    }

    @Override
    public List<RecipeListModel> getAll() {
        return recipe_mapper.toListModelList(recipe_repository.getAll());
    }

    @Override
    public RecipeDetailModel save(RecipeDetailModel model) {
        recipe_repository.add(recipe_mapper.toEntity(model));

        return model; //todo - nutné vraciať model
    }

    public List<RecipeListModel> FilterRecipes(RecipeFilterModel filtermodel) {

        return new ArrayList<>(); //TODO
    }
}
