package gusto.DAL.repository.interfaces;

import gusto.DAL.entities.CategoryEntity;
import gusto.DAL.entities.IngredientEntity;
import gusto.DAL.entities.RecipeEntity;

import java.util.List;

public interface RecipeRepository extends CrudRepository<RecipeEntity> {

    List<RecipeEntity> getByName(String name);

    List<RecipeEntity> getByCategory(CategoryEntity category);

    List<RecipeEntity> getByIngredient(IngredientEntity ingredient);
}
