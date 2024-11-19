package gusto.persistence.repository.interfaces;

import com.github.sviperll.result4j.Result;
import gusto.persistence.entities.IngredientEntity;

public interface IngredientRepository extends Repository<IngredientEntity> {
    Result<IngredientEntity, String> getByName(String name);
}
