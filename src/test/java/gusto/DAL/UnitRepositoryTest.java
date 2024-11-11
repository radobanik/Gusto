package gusto.DAL;

import com.github.sviperll.result4j.Result;
import gusto.COMMON.enums.BaseUnit;
import gusto.DAL.entities.UnitEntity;
import gusto.DAL.repository.UnitRepositoryImpl;
import gusto.DAL.repository.interfaces.UnitRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class UnitRepositoryTest extends DALTestsBase {

    private final UnitRepository unitRepository;

    UnitRepositoryTest() {
        unitRepository = new UnitRepositoryImpl(dbContext);
    }

    @BeforeEach
    public void setUp() {
        dbContext.cleanDatabase();
    }

    @AfterEach
    public void tearDown() {
        dbContext.dropAllTables();
    }

    @Test
    public void testAddAndGetById() {
        var unit = new UnitEntity("Kilogram", BaseUnit.GRAM, 1000.0, true);
        var addResult = unitRepository.add(unit);
        assertInstanceOf(Result.Success.class, addResult);

        var retrievedResult = unitRepository.getById(1);
        assertInstanceOf(Result.Success.class, retrievedResult);
        var retrievedUnit = ((Result.Success<UnitEntity, String>) retrievedResult).result();

        assertEquals("Kilogram", retrievedUnit.name());
        assertEquals(BaseUnit.GRAM, retrievedUnit.baseUnit());
        assertEquals(1000.0, retrievedUnit.quantityBaseUnit());
    }

    @Test
    public void testUpdate() {
        var unit = new UnitEntity("Liter", BaseUnit.MILLILITER, 250.0, true);
        unitRepository.add(unit);

        var getResult = unitRepository.getById(1);
        assertInstanceOf(Result.Success.class, getResult);
        var existingUnit = ((Result.Success<UnitEntity, String>) getResult).result();

        var updatedUnit = new UnitEntity(existingUnit.id(), "Liter", BaseUnit.MILLILITER, 1000.0, true);
        var updateResult = unitRepository.update(updatedUnit);
        assertInstanceOf(Result.Success.class, updateResult);

        var retrievedResult = unitRepository.getById(1);
        assertInstanceOf(Result.Success.class, retrievedResult);
        var retrievedUnit = ((Result.Success<UnitEntity, String>) retrievedResult).result();

        assertEquals(BaseUnit.MILLILITER, retrievedUnit.baseUnit());
        assertEquals(1000.0, retrievedUnit.quantityBaseUnit());
    }

    @Test
    public void testDelete() {
        var unit = new UnitEntity(0, "Gram", BaseUnit.GRAM, 1.0, true);
        unitRepository.add(unit);

        var retrievedResult = unitRepository.getById(1);
        assertInstanceOf(Result.Success.class, retrievedResult);

        var deleteResult = unitRepository.delete(1);
        assertInstanceOf(Result.Success.class, deleteResult);

        retrievedResult = unitRepository.getById(1);
        assertInstanceOf(Result.Error.class, retrievedResult);
    }

    @Test
    public void testGetAll() {
        unitRepository.add(new UnitEntity("Cup", BaseUnit.GRAM, 250.0, true));
        unitRepository.add(new UnitEntity("Kilogram", BaseUnit.GRAM, 1000.0, true));

        var result = unitRepository.getAll();
        assertInstanceOf(Result.Success.class, result);

        var units = ((Result.Success<List<UnitEntity>, String>) result).result();
        assertEquals(2, units.size());
        assertTrue(units.stream().anyMatch(u -> "Cup".equals(u.name())));
        assertTrue(units.stream().anyMatch(u -> "Kilogram".equals(u.name())));
    }

    @Test
    public void testGetAllDerivedFromGrams() {
        unitRepository.add(new UnitEntity(0, "Gram", BaseUnit.GRAM, 1.0, true));
        unitRepository.add(new UnitEntity(0, "Milligram", BaseUnit.GRAM, 0.001, true));
        unitRepository.add(new UnitEntity(0, "Cup", BaseUnit.MILLILITER, 300.0, true));

        var result = unitRepository.getAllDerivedFromGrams();
        assertInstanceOf(Result.Success.class, result);

        var grams = ((Result.Success<List<UnitEntity>, String>) result).result();
        assertEquals(2, grams.size());
        assertEquals("Gram", grams.get(0).name());
        assertEquals("Milligram", grams.get(1).name());
    }

    @Test
    public void testGetAllDerivedFromMilliliter() {
        unitRepository.add(new UnitEntity(0, "Milliliter", BaseUnit.MILLILITER, 1.0, true));
        unitRepository.add(new UnitEntity(0, "Centiliter", BaseUnit.MILLILITER, 0.01, true));
        unitRepository.add(new UnitEntity(0, "Cup", BaseUnit.GRAM, 300.0, true));

        var result = unitRepository.getAllDerivedFromMilliliter();
        assertInstanceOf(Result.Success.class, result);

        var milliliters = ((Result.Success<List<UnitEntity>, String>) result).result();
        assertEquals(2, milliliters.size());
        assertEquals("Milliliter", milliliters.get(0).name());
        assertEquals("Centiliter", milliliters.get(1).name());
    }
}
