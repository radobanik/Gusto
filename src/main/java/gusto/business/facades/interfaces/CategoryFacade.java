package gusto.business.facades.interfaces;

import com.github.sviperll.result4j.Result;
import gusto.business.models.CategoryModel;

public interface CategoryFacade extends FacadeBase<CategoryModel, CategoryModel> {
    Result<CategoryModel, String> getByName(String name);
}
