package gusto.business.facades.interfaces;

import com.github.sviperll.result4j.Result;
import gusto.business.models.IngredientModel;

public interface IIngredientFacade extends IFacadeBase<IngredientModel, IngredientModel> {
    Result<IngredientModel, String> getByName(String name);
}
