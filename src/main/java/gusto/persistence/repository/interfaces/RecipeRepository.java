package gusto.persistence.repository.interfaces;

import com.github.sviperll.result4j.Result;
import gusto.common.utils.Error;
import gusto.persistence.entities.RecipeEntity;

import java.util.List;

public interface RecipeRepository extends Repository<RecipeEntity> {
    Result<RecipeEntity, Error> getByName(String name);

    Result<List<RecipeEntity>, Error> getAllByCategoryId(int categoryId);
}
