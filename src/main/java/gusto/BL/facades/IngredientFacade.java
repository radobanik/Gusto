package gusto.BL.facades;

import gusto.BL.facades.interfaces.IIngredientFacade;
import gusto.BL.mappers.IngredientMapper;
import gusto.BL.models.IngredientModel;
import gusto.DAL.repository.IngredientRepositoryImpl;

import java.util.List;

public class IngredientFacade implements IIngredientFacade { //extends FacadeBase<IngredientModel, IngredientModel>

    private final IngredientMapper ingredientMapper;

    private final IngredientRepositoryImpl ingredientRepository;

    public IngredientFacade(IngredientRepositoryImpl ingredientRepository) {
        ingredientMapper = IngredientMapper.INSTANCE;
        this.ingredientRepository = ingredientRepository;
    }

    @Override
    public void delete(int id) {
        ingredientRepository.delete(id);
    }

    @Override
    public IngredientModel get(int id) {
        return ingredientMapper.toModel(null);//ingredientRepository.getById(id));
    }

    @Override
    public List<IngredientModel> getAll() {
        return ingredientMapper.toModelList(null);//ingredientRepository.getAll());
    }

    @Override
    public IngredientModel save(IngredientModel model) {
        ingredientRepository.add(ingredientMapper.toEntity(model));

        return model; //todo - nutné vraciať model
    }
}
