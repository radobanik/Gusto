package gusto.persistence.repository.interfaces;

import com.github.sviperll.result4j.Result;
import gusto.persistence.entities.RecipeIngredientEntity;

import java.util.List;

public interface RecipeIngredientRepository extends Repository<RecipeIngredientEntity> {
    Result<List<RecipeIngredientEntity>, String> getByIngredientId(int ingredientId);

    Result<List<RecipeIngredientEntity>, String> getByRecipeId(int recipeId);

    Result<List<RecipeIngredientEntity>, String> getByUnitId(int unitId);

    Result<Void, String> deleteByRecipeId(int recipeId);
}

