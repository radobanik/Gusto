package gusto.persistence.repository.interfaces;

import com.github.sviperll.result4j.Result;
import gusto.common.utils.Error;
import gusto.persistence.entities.RecipeIngredientEntity;

import java.util.List;

public interface RecipeIngredientRepository extends Repository<RecipeIngredientEntity> {
    Result<List<RecipeIngredientEntity>, Error> getByIngredientId(int ingredientId);

    Result<List<RecipeIngredientEntity>, Error> getByRecipeId(int recipeId);

    Result<List<RecipeIngredientEntity>, Error> getByUnitId(int unitId);

    Result<Void, Error> deleteByRecipeId(int recipeId);
}

