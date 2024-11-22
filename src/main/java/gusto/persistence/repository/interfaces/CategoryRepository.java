package gusto.persistence.repository.interfaces;

import com.github.sviperll.result4j.Result;
import gusto.common.utils.Error;
import gusto.persistence.entities.CategoryEntity;

import java.util.List;
import java.util.Map;

public interface CategoryRepository extends Repository<CategoryEntity> {
    Result<CategoryEntity, Error> getByName(String name);

    Result<Map<Integer, CategoryEntity>, Error> getCategoriesByRecipeIds(List<Integer> recipeIds);
}
