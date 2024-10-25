package gusto.DAL.repository.interfaces;

import gusto.DAL.entities.UnitEntity;

import java.util.List;

public interface UnitRepository extends CrudRepository<UnitEntity> {

    List<UnitEntity> getAllDerivedFromGrams();

    List<UnitEntity> getAllDerivedFromMilliliter();
}
