package gusto.business.facades.interfaces;

import com.github.sviperll.result4j.Result;
import gusto.business.models.RecipeDetailModel;
import gusto.business.models.RecipeListModel;

public interface IRecipeFacade extends IFacadeBase<RecipeListModel, RecipeDetailModel> {
    Result<RecipeDetailModel, String> getByName(String name);
}
