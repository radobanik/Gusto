package gusto.BL.facades;

import gusto.BL.facades.interfaces.IRecipeFacade;
import gusto.BL.mappers.RecipeMapper;
import gusto.BL.models.RecipeDetailModel;
import gusto.BL.models.RecipeFilterModel;
import gusto.BL.models.RecipeListModel;
import gusto.DAL.repository.RecipeRepositoryImpl;

import java.util.ArrayList;
import java.util.List;

public class RecipeFacade implements IRecipeFacade {//extends FacadeBase<RecipeListModel, RecipeDetailModel>

    private final RecipeMapper recipeMapper;

    private final RecipeRepositoryImpl recipeRepository;

    public RecipeFacade(RecipeRepositoryImpl recipeRepository) {
        recipeMapper = RecipeMapper.INSTANCE;
        this.recipeRepository = recipeRepository;
    }

    @Override
    public void delete(int id) {
        recipeRepository.delete(id);
    }

    @Override
    public RecipeDetailModel get(int id) {
        return recipeMapper.toDetailModel(null);//recipeRepository.getById(id));
    }

    @Override
    public List<RecipeListModel> getAll() {
        return recipeMapper.toListModelList(null);//recipeRepository.getAll());
    }

    @Override
    public RecipeDetailModel save(RecipeDetailModel model) {
        recipeRepository.add(recipeMapper.toEntity(model));

        return model; //todo - nutné vraciať model
    }

    public List<RecipeListModel> FilterRecipes(RecipeFilterModel filtermodel) {

        return new ArrayList<>(); //TODO
    }
}
