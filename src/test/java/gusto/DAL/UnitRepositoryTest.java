package gusto.DAL;

import com.github.sviperll.result4j.Result;
import gusto.APP.config.ConfigLoader;
import gusto.COMMON.enums.BaseUnit;
import gusto.DAL.database.H2DbContext;
import gusto.DAL.entities.UnitEntity;
import gusto.DAL.repository.UnitRepositoryImpl;
import gusto.DAL.repository.interfaces.UnitRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class UnitRepositoryTest {

    private UnitRepository unitRepository;
    private H2DbContext dbContext;

    @BeforeEach
    public void setUp() {
        dbContext = new H2DbContext(new ConfigLoader());
        unitRepository = new UnitRepositoryImpl(dbContext);
        dbContext.cleanDatabase();
    }

    @AfterEach
    public void tearDown() {
        dbContext.dropAllTables();
    }

    @Test
    public void testAddAndGetById() {
        UnitEntity unit = new UnitEntity("Kilogram", BaseUnit.GRAM, 1000.0, false);
        Result<UnitEntity, String> addResult = unitRepository.add(unit);
        assertInstanceOf(Result.Success.class, addResult);

        Result<UnitEntity, String> retrievedResult = unitRepository.getById(1);
        assertTrue(retrievedResult instanceof Result.Success<UnitEntity, String> success);
        UnitEntity retrievedUnit = ((Result.Success<UnitEntity, String>) retrievedResult).result();

        assertEquals("Kilogram", retrievedUnit.name());
        assertEquals(BaseUnit.GRAM, retrievedUnit.baseUnit());
        assertEquals(1000.0, retrievedUnit.quantityBaseUnit());
    }

    @Test
    public void testUpdate() {
        UnitEntity unit = new UnitEntity("Liter", BaseUnit.MILLILITER, 250.0, false);
        unitRepository.add(unit);

        Result<UnitEntity, String> getResult = unitRepository.getById(1);
        assertTrue(getResult instanceof Result.Success<UnitEntity, String> success);
        UnitEntity existingUnit = ((Result.Success<UnitEntity, String>) getResult).result();

        UnitEntity updatedUnit = new UnitEntity(existingUnit.id(), "Liter", BaseUnit.MILLILITER, 1000.0, false);
        Result<UnitEntity, String> updateResult = unitRepository.update(updatedUnit);
        assertInstanceOf(Result.Success.class, updateResult);

        Result<UnitEntity, String> retrievedResult = unitRepository.getById(1);
        assertTrue(retrievedResult instanceof Result.Success<UnitEntity, String> updatedSuccess);
        UnitEntity retrievedUnit = ((Result.Success<UnitEntity, String>) retrievedResult).result();

        assertEquals(BaseUnit.MILLILITER, retrievedUnit.baseUnit());
        assertEquals(1000.0, retrievedUnit.quantityBaseUnit());
    }

    @Test
    public void testDelete() {
        UnitEntity unit = new UnitEntity(0, "Gram", BaseUnit.GRAM, 1.0, false);
        unitRepository.add(unit);

        Result<UnitEntity, String> retrievedResult = unitRepository.getById(1);
        assertInstanceOf(Result.Success.class, retrievedResult);

        Result<Void, String> deleteResult = unitRepository.delete(1);
        assertInstanceOf(Result.Success.class, deleteResult);

        retrievedResult = unitRepository.getById(1);
        assertInstanceOf(Result.Error.class, retrievedResult);
    }

    @Test
    public void testGetAll() {
        unitRepository.add(new UnitEntity("Cup", BaseUnit.GRAM, 250.0, false));
        unitRepository.add(new UnitEntity("Kilogram", BaseUnit.GRAM, 1000.0, false));

        Result<List<UnitEntity>, String> result = unitRepository.getAll();
        assertTrue(result instanceof Result.Success<List<UnitEntity>, String> success);

        List<UnitEntity> units = ((Result.Success<List<UnitEntity>, String>) result).result();
        assertEquals(2, units.size());
        assertTrue(units.stream().anyMatch(u -> "Cup".equals(u.name())));
        assertTrue(units.stream().anyMatch(u -> "Kilogram".equals(u.name())));
    }

    @Test
    public void testGetAllDerivedFromGrams() {
        unitRepository.add(new UnitEntity(0, "Gram", BaseUnit.GRAM, 1.0, false));
        unitRepository.add(new UnitEntity(0, "Milligram", BaseUnit.GRAM, 0.001, false));
        unitRepository.add(new UnitEntity(0, "Cup", BaseUnit.MILLILITER, 300.0, false));

        Result<List<UnitEntity>, String> result = unitRepository.getAllDerivedFromGrams();
        assertTrue(result instanceof Result.Success<List<UnitEntity>, String> success);

        List<UnitEntity> grams = ((Result.Success<List<UnitEntity>, String>) result).result();
        assertEquals(2, grams.size());
        assertEquals("Gram", grams.get(0).name());
        assertEquals("Milligram", grams.get(1).name());
    }

    @Test
    public void testGetAllDerivedFromMilliliter() {
        unitRepository.add(new UnitEntity(0, "Milliliter", BaseUnit.MILLILITER, 1.0, false));
        unitRepository.add(new UnitEntity(0, "Centiliter", BaseUnit.MILLILITER, 0.01, false));
        unitRepository.add(new UnitEntity(0, "Cup", BaseUnit.GRAM, 300.0, false));

        Result<List<UnitEntity>, String> result = unitRepository.getAllDerivedFromMilliliter();
        assertTrue(result instanceof Result.Success<List<UnitEntity>, String> success);

        List<UnitEntity> milliliters = ((Result.Success<List<UnitEntity>, String>) result).result();
        assertEquals(2, milliliters.size());
        assertEquals("Milliliter", milliliters.get(0).name());
        assertEquals("Centiliter", milliliters.get(1).name());
    }
}
