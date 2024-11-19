package gusto.persistence.repository.interfaces;

import com.github.sviperll.result4j.Result;
import gusto.persistence.entities.CategoryEntity;

import java.util.List;
import java.util.Map;

public interface CategoryRepository extends Repository<CategoryEntity> {
    Result<CategoryEntity, String> getByName(String name);

    Result<Map<Integer, CategoryEntity>, String> getCategoriesByRecipeIds(List<Integer> recipeIds);
}
