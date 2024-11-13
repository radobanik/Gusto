package gusto.BL.facades.interfaces;

import com.github.sviperll.result4j.Result;
import gusto.BL.models.RecipeDetailModel;
import gusto.BL.models.RecipeListModel;

public interface IRecipeFacade extends IFacadeBase<RecipeListModel, RecipeDetailModel> {
    Result<RecipeDetailModel, String> getByName(String name);
}
