package gusto.business.facades.interfaces;

import com.github.sviperll.result4j.Result;
import gusto.business.models.UnitModel;

public interface UnitFacade extends FacadeBase<UnitModel, UnitModel> {
    Result<UnitModel, String> getByName(String name);
}
