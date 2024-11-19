package gusto.business.facades.interfaces;

import com.github.sviperll.result4j.Result;
import gusto.business.models.UnitModel;

public interface IUnitFacade extends IFacadeBase<UnitModel, UnitModel> {
    Result<UnitModel, String> getByName(String name);
}
