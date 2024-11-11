package gusto.DAL.repository.interfaces;

import com.github.sviperll.result4j.Result;
import gusto.DAL.entities.RecipeEntity;

import java.util.List;

public interface RecipeRepository extends Repository<RecipeEntity> {
    Result<RecipeEntity, String> getByName(String name);
    
    Result<List<RecipeEntity>, String> getAllByCategoryId(int categoryId);
}
