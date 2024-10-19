package gusto.DAL.repository.interfaces;

import gusto.DAL.entity.IngredientEntity;
import gusto.DAL.entity.RecipeEntity;
import gusto.DAL.entity.UnitEntity;

import java.util.List;

public interface IngredientRepository extends CrudRepository<IngredientEntity> {

    List<IngredientEntity> getByName(String name);
    List<IngredientEntity> getByRecipe(int recipeId);
}
