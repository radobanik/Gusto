package gusto.BL.facades;

import gusto.BL.facades.interfaces.IRecipeIngredientFacade;
import gusto.BL.mappers.RecipeIngredientMapper;
import gusto.BL.models.RecipeIngredientModel;
import gusto.DAL.repository.RecipeIngredientRepositoryImpl;

import java.util.List;

public class RecipeIngredientFacade implements IRecipeIngredientFacade {

    private final RecipeIngredientMapper recipeIngredientMapper;

    private final RecipeIngredientRepositoryImpl recipeIngredientRepository;

    public RecipeIngredientFacade(RecipeIngredientRepositoryImpl recipeIngredientRepository) {
        recipeIngredientMapper = RecipeIngredientMapper.INSTANCE;
        this.recipeIngredientRepository = recipeIngredientRepository;
    }

    @Override
    public void delete(int id) {
        recipeIngredientRepository.delete(id);
    }

    @Override
    public RecipeIngredientModel get(int id) {
        return recipeIngredientMapper.toModel(null);//recipeIngredientRepository.getById(id));
    }

    @Override
    public List<RecipeIngredientModel> getAll() {
        return recipeIngredientMapper.toModelList(null);//;recipeIngredientRepository.getAll());
    }

    @Override
    public RecipeIngredientModel save(RecipeIngredientModel model) {
        recipeIngredientRepository.add(recipeIngredientMapper.toEntity(model));

        return model; //todo - nutné vraciať model
    }
}
