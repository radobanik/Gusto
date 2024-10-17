package gusto.DAL.repository.interfaces;

import gusto.DAL.entity.Unit;

import java.util.List;

public interface UnitRepository extends CrudRepository<Unit> {

    List<Unit> getAllDerivedFromGrams();
    List<Unit> getAllDerivedFromMilliliter();
}
