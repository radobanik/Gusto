package gusto.DAL.repository.interfaces;

import gusto.DAL.entity.Category;
import gusto.DAL.entity.Ingredient;
import gusto.DAL.entity.Recipe;

import java.util.List;

public interface RecipeRepository extends CrudRepository<Recipe> {

    List<Recipe> getByName(String name);
    List<Recipe> getByCategory(Category category);
    List<Recipe> getByIngredient(Ingredient ingredient);
}
