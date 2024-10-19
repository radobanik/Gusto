package gusto.DAL.database.tests;

import gusto.DAL.entity.UnitEntity;
import gusto.COMMON.enums.BaseUnit;
import gusto.DAL.repository.UnitRepositoryImpl;
import gusto.DAL.database.H2DbContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class UnitRepositoryImplTest {

    private UnitRepositoryImpl unitRepository;
    private H2DbContext dbContext;

    @BeforeEach
    public void setUp() {
        dbContext = new H2DbContext();
        unitRepository = new UnitRepositoryImpl(dbContext);
        dbContext.cleanDatabase();
    }

    @AfterEach
    public void tearDown() {
        dbContext.dropAllTables();
    }

    @Test
    public void testAddAndGetById() {
        UnitEntity unit = new UnitEntity("Kilogram", BaseUnit.GRAM, 1000.0);
        unitRepository.add(unit);

        UnitEntity retrievedUnit = unitRepository.getById(1);
        assertNotNull(retrievedUnit);
        assertEquals("Kilogram", retrievedUnit.getName());
        assertEquals(BaseUnit.GRAM, retrievedUnit.getBaseUnit());
        assertEquals(1000.0, retrievedUnit.getQuantityBaseUnit());
    }

    @Test
    public void testUpdate() {
        UnitEntity unit = new UnitEntity("Liter", BaseUnit.MILLILITER, 250.0);
        unitRepository.add(unit);

        unit = unitRepository.getById(1);
        UnitEntity updatedUnit = new UnitEntity(unit.getId(), "Liter", BaseUnit.MILLILITER, 1000.0);
        unitRepository.update(updatedUnit);

        var all = unitRepository.getAll();
        UnitEntity retrievedUnit = unitRepository.getById(1);
        assertNotNull(retrievedUnit);
        assertEquals(BaseUnit.MILLILITER, retrievedUnit.getBaseUnit());
        assertEquals(1000.0, retrievedUnit.getQuantityBaseUnit());
    }

    @Test
    public void testDelete() {
        UnitEntity unit = new UnitEntity(0, "Gram", BaseUnit.GRAM, 1.0);
        unitRepository.add(unit);

        UnitEntity retrievedUnit = unitRepository.getById(1);
        assertNotNull(retrievedUnit);

        unitRepository.delete(1);

        retrievedUnit = unitRepository.getById(1);
        assertNull(retrievedUnit);
    }

    @Test
    public void testGetAll() {
        unitRepository.add(new UnitEntity("Cup", BaseUnit.GRAM, 250.0));
        unitRepository.add(new UnitEntity("Kilogram", BaseUnit.GRAM, 1000.0));

        List<UnitEntity> units = unitRepository.getAll();
        assertEquals(2, units.size());
        assertTrue(units.stream().anyMatch(u -> "Cup".equals(u.getName())));
        assertTrue(units.stream().anyMatch(u -> "Kilogram".equals(u.getName())));
    }

    @Test
    public void testGetAllDerivedFromGrams() {
        unitRepository.add(new UnitEntity(0, "Gram", BaseUnit.GRAM, 1.0));
        unitRepository.add(new UnitEntity(0, "Milligram", BaseUnit.GRAM, 0.001));
        unitRepository.add(new UnitEntity(0, "Cup", BaseUnit.MILLILITER, 300.0));

        List<UnitEntity> grams = unitRepository.getAllDerivedFromGrams();
        assertEquals(2, grams.size());
        assertEquals("Gram", grams.get(0).getName());
        assertEquals("Milligram", grams.get(1).getName());
    }

    @Test
    public void testGetAllDerivedFromMilliliter() {
        unitRepository.add(new UnitEntity(0, "Milliliter", BaseUnit.MILLILITER, 1.0));
        unitRepository.add(new UnitEntity(0, "Centiliter", BaseUnit.MILLILITER, 0.01));
        unitRepository.add(new UnitEntity(0, "Cup", BaseUnit.GRAM, 300.0));

        List<UnitEntity> milliliters = unitRepository.getAllDerivedFromMilliliter();
        assertEquals(2, milliliters.size());
        assertEquals("Milliliter", milliliters.get(0).getName());
        assertEquals("Centiliter", milliliters.get(1).getName());
    }
}
