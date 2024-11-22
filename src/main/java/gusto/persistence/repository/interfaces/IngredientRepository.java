package gusto.persistence.repository.interfaces;

import com.github.sviperll.result4j.Result;
import gusto.common.utils.Error;
import gusto.persistence.entities.IngredientEntity;

public interface IngredientRepository extends Repository<IngredientEntity> {
    Result<IngredientEntity, Error> getByName(String name);
}
