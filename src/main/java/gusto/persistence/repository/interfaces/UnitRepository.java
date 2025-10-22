package gusto.persistence.repository.interfaces;

import com.github.sviperll.result4j.Result;
import gusto.common.utils.Error;
import gusto.persistence.entities.UnitEntity;

import java.util.List;

public interface UnitRepository extends Repository<UnitEntity> {
    Result<UnitEntity, Error> getByName(String name);

    Result<List<UnitEntity>, Error> getAllDerivedFromGrams();

    Result<List<UnitEntity>, Error> getAllDerivedFromMilliliter();
}
