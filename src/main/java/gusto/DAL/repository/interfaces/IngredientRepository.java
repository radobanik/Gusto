package gusto.DAL.repository.interfaces;

import gusto.DAL.entity.Ingredient;
import gusto.DAL.entity.Unit;

import java.util.List;

public interface IngredientRepository extends CrudRepository<Ingredient> {

    List<Ingredient> getByName(String name);
    List<Ingredient> getByUnit(Unit unit);
}
