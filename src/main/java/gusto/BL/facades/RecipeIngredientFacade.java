package gusto.BL.facades;

import gusto.BL.facades.interfaces.IRecipeIngredientFacade;
import gusto.BL.mappers.RecipeIngredientMapper;
import gusto.BL.models.RecipeIngredientModel;
import gusto.DAL.database.interfaces.DbContext;
import gusto.DAL.repository.RecipeIngredientRepositoryImpl;

import java.util.List;

public class RecipeIngredientFacade implements IRecipeIngredientFacade {

    private final RecipeIngredientMapper recipe_ingredient_mapper;

    private final RecipeIngredientRepositoryImpl recipe_ingredient_repository;

    public RecipeIngredientFacade(DbContext dbContext){

        recipe_ingredient_mapper = RecipeIngredientMapper.INSTANCE;
        recipe_ingredient_repository = new RecipeIngredientRepositoryImpl(dbContext);
    }


    @Override
    public void delete(int id) {
        recipe_ingredient_repository.delete(id);
    }

    @Override
    public RecipeIngredientModel get(int id) {
        return recipe_ingredient_mapper.toModel(recipe_ingredient_repository.getById(id));
    }

    @Override
    public List<RecipeIngredientModel> getAll() {
        return recipe_ingredient_mapper.toModelList(recipe_ingredient_repository.getAll());
    }

    @Override
    public RecipeIngredientModel save(RecipeIngredientModel model) {
        recipe_ingredient_repository.add(recipe_ingredient_mapper.toEntity(model));

        return model; //todo - nutné vraciať model
    }
}
