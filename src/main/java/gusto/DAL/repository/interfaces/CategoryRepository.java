package gusto.DAL.repository.interfaces;

import com.github.sviperll.result4j.Result;
import gusto.DAL.entities.CategoryEntity;

import java.util.List;
import java.util.Map;

public interface CategoryRepository extends Repository<CategoryEntity> {
    Result<Map<Integer, CategoryEntity>, String> getCategoriesByRecipeIds(List<Integer> recipeIds);
}
