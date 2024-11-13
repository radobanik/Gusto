package gusto.BL.facades.interfaces;

import com.github.sviperll.result4j.Result;
import gusto.BL.models.CategoryModel;

public interface ICategoryFacade extends IFacadeBase<CategoryModel, CategoryModel> {
    Result<CategoryModel, String> getByName(String name);
}
