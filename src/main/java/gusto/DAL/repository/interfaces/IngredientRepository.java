package gusto.DAL.repository.interfaces;

import gusto.DAL.entities.IngredientEntity;

import java.util.List;

public interface IngredientRepository extends CrudRepository<IngredientEntity> {

    List<IngredientEntity> getByName(String name);

    List<IngredientEntity> getByRecipe(int recipeId);
}
