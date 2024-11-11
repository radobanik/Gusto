package gusto.DAL.repository.interfaces;

import com.github.sviperll.result4j.Result;
import gusto.DAL.entities.UnitEntity;

import java.util.List;

public interface UnitRepository extends Repository<UnitEntity> {
    Result<UnitEntity, String> getByName(String name);

    Result<List<UnitEntity>, String> getAllDerivedFromGrams();

    Result<List<UnitEntity>, String> getAllDerivedFromMilliliter();
}
