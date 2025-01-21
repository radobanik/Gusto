package gusto.business.facades.interfaces;

import com.github.sviperll.result4j.Result;
import gusto.business.models.RecipeDetailModel;
import gusto.business.models.RecipeListModel;

public interface RecipeFacade extends FacadeBase<RecipeListModel, RecipeDetailModel> {
    Result<RecipeDetailModel, String> getByName(String name);

    Result<Double, String> getOverallNutritionValue(int id);
}
