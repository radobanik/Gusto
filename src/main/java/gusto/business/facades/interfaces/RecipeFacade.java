package gusto.business.facades.interfaces;

import com.github.sviperll.result4j.Result;
import gusto.business.models.RecipeDetailModel;
import gusto.business.models.RecipeIngredientModel;
import gusto.business.models.RecipeListModel;

import java.util.List;

public interface RecipeFacade extends FacadeBase<RecipeListModel, RecipeDetailModel> {
    Result<RecipeDetailModel, String> getByName(String name);

    Result<Double, String> getOverallNutritionValue(int id);
    Double getOverallNutritionValue(List<RecipeIngredientModel> ingredients);
}
