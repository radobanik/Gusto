package gusto.DAL.repository.interfaces;

import gusto.DAL.entity.CategoryEntity;
import gusto.DAL.entity.IngredientEntity;
import gusto.DAL.entity.RecipeEntity;

import java.util.List;

public interface RecipeRepository extends CrudRepository<RecipeEntity> {

    List<RecipeEntity> getByName(String name);

    List<RecipeEntity> getByCategory(CategoryEntity category);

    List<RecipeEntity> getByIngredient(IngredientEntity ingredient);
}
