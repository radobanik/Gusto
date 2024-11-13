package gusto.BL.facades.interfaces;

import com.github.sviperll.result4j.Result;
import gusto.BL.models.IngredientModel;

public interface IIngredientFacade extends IFacadeBase<IngredientModel, IngredientModel> {
    Result<IngredientModel, String> getByName(String name);
}
