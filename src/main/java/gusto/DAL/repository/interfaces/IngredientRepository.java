package gusto.DAL.repository.interfaces;

import com.github.sviperll.result4j.Result;
import gusto.DAL.entities.IngredientEntity;

public interface IngredientRepository extends Repository<IngredientEntity> {
    Result<IngredientEntity, String> getByName(String name);
}
