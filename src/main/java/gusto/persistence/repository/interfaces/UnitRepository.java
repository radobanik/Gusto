package gusto.persistence.repository.interfaces;

import com.github.sviperll.result4j.Result;
import gusto.persistence.entities.UnitEntity;

import java.util.List;

public interface UnitRepository extends Repository<UnitEntity> {
    Result<UnitEntity, String> getByName(String name);

    Result<List<UnitEntity>, String> getAllDerivedFromGrams();

    Result<List<UnitEntity>, String> getAllDerivedFromMilliliter();
}
