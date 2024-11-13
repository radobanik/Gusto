package gusto.BL.facades.interfaces;

import com.github.sviperll.result4j.Result;
import gusto.BL.models.UnitModel;

public interface IUnitFacade extends IFacadeBase<UnitModel, UnitModel> {
    Result<UnitModel, String> getByName(String name);
}
