package gusto.BL.facades;

import gusto.BL.facades.interfaces.IIngredientFacade;
import gusto.BL.mappers.IngredientMapper;
import gusto.BL.models.IngredientModel;
import gusto.DAL.database.interfaces.DbContext;
import gusto.DAL.repository.IngredientRepositoryImpl;

import java.util.List;

public class IngredientFacade implements IIngredientFacade { //extends FacadeBase<IngredientModel, IngredientModel>

    private final IngredientMapper ingredient_mapper;

    private final IngredientRepositoryImpl ingredientRepository;

    private final DbContext dbContext;

    public IngredientFacade(DbContext dbContext) {
        this.dbContext = dbContext;
        ingredientRepository = new IngredientRepositoryImpl(dbContext);

        ingredient_mapper = IngredientMapper.INSTANCE;
    }

    @Override
    public void delete(int id) {
        ingredientRepository.delete(id);
    }

    @Override
    public IngredientModel get(int id) {
        return ingredient_mapper.toModel(ingredientRepository.getById(id));
    }

    @Override
    public List<IngredientModel> getAll() {
        return ingredient_mapper.toModelList(ingredientRepository.getAll());
    }

    @Override
    public IngredientModel save(IngredientModel model) {
        ingredientRepository.add(ingredient_mapper.toEntity(model));

        return model; //todo - nutné vraciať model
    }
}
