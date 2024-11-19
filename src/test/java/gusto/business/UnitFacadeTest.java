package gusto.business;

import com.github.sviperll.result4j.Result;
import gusto.AppContext;
import gusto.business.facades.interfaces.IUnitFacade;
import gusto.business.models.UnitModel;
import gusto.common.enums.BaseUnit;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class UnitFacadeTest extends BLTestsBase {

    private final IUnitFacade unitFacade;

    UnitFacadeTest() {
        unitFacade = AppContext.getContext().getBean(IUnitFacade.class);
    }

    @BeforeEach
    public void setUp() {
        cleanDatabase();
    }

    @AfterEach
    public void tearDown() {
        dropDatabase();
    }

    @Test
    public void testAddUnit() {
        // Arrange
        var newUnit = new UnitModel("Test Unit", BaseUnit.GRAM, 1.0, true);

        // Act
        var savedResult = unitFacade.save(newUnit);

        // Assert
        assertInstanceOf(Result.Success.class, savedResult);
        var savedUnit = ((Result.Success<UnitModel, List<String>>) savedResult).result();
        assertNotNull(savedUnit);
        assertEquals("Test Unit", savedUnit.name());
        assertEquals(BaseUnit.GRAM, savedUnit.baseUnit());
        assertEquals(1.0, savedUnit.quantityBaseUnit());
        assertNotEquals(0, savedUnit.id());
    }

    @Test
    public void testGetUnit() {
        // Arrange
        var newUnit = new UnitModel("Another Unit", BaseUnit.MILLILITER, 0.5, true);
        var savedResult = unitFacade.save(newUnit);
        assertInstanceOf(Result.Success.class, savedResult);
        var savedUnit = ((Result.Success<UnitModel, List<String>>) savedResult).result();

        // Act
        var retrievedResult = unitFacade.get(savedUnit.id());

        // Assert
        assertInstanceOf(Result.Success.class, retrievedResult);
        var retrievedUnit = ((Result.Success<UnitModel, String>) retrievedResult).result();
        assertNotNull(retrievedUnit);
        assertEquals(savedUnit.id(), retrievedUnit.id());
        assertEquals("Another Unit", retrievedUnit.name());
        assertEquals(BaseUnit.MILLILITER, retrievedUnit.baseUnit());
        assertEquals(0.5, retrievedUnit.quantityBaseUnit());
    }

    @Test
    public void testGetNonExistentUnit() {
        // Act
        var result = unitFacade.get(999);

        // Assert
        assertInstanceOf(Result.Error.class, result);
    }

    @Test
    public void testGetAllUnits() {
        // Arrange
        var unit1 = new UnitModel("Unit One", BaseUnit.GRAM, 1.0, true);
        var unit2 = new UnitModel("Unit Two", BaseUnit.MILLILITER, 1.0, true);
        unitFacade.save(unit1);
        unitFacade.save(unit2);

        // Act
        var allResult = unitFacade.getAll();

        // Assert
        assertInstanceOf(Result.Success.class, allResult);
        var allUnits = ((Result.Success<List<UnitModel>, String>) allResult).result();
        assertNotNull(allUnits);
        assertTrue(allUnits.size() >= 2);
    }

    @Test
    public void testDeleteUnit() {
        // Arrange
        var newUnit = new UnitModel("To Be Deleted", BaseUnit.GRAM, 1.0, true);
        var savedResult = unitFacade.save(newUnit);
        assertInstanceOf(Result.Success.class, savedResult);
        var savedUnit = ((Result.Success<UnitModel, List<String>>) savedResult).result();

        // Act
        var deleteResult = unitFacade.delete(savedUnit.id());

        // Assert
        assertInstanceOf(Result.Success.class, deleteResult);
        assertNull(((Result.Success<Void, String>) deleteResult).result());

        var retrievedResult = unitFacade.get(savedUnit.id());
        assertInstanceOf(Result.Error.class, retrievedResult);
    }

    @Test
    public void testDeleteNonExistentUnit() {
        // Act & Assert
        assertDoesNotThrow(() -> {
            var result = unitFacade.delete(999);
            assertInstanceOf(Result.Error.class, result);
        });
    }

    @Test
    public void testAddUnitWithEmptyName() {
        // Arrange
        var newUnit = new UnitModel("", BaseUnit.GRAM, 1.0, true);

        // Act
        var savedResult = unitFacade.save(newUnit);

        // Assert
        assertInstanceOf(Result.Error.class, savedResult);
        assertFalse(((Result.Error<UnitModel, List<String>>) savedResult).error().isEmpty());
    }

    @Test
    public void testAddUnitWithNullName() {
        // Arrange
        var newUnit = new UnitModel(null, BaseUnit.GRAM, 1.0, true);

        // Act
        var savedResult = unitFacade.save(newUnit);

        // Assert
        assertInstanceOf(Result.Error.class, savedResult);
        assertFalse(((Result.Error<UnitModel, List<String>>) savedResult).error().isEmpty());
    }

    @Test
    public void testAddUnitWithZeroQuantityBaseUnit() {
        // Arrange
        var newUnit = new UnitModel("Invalid Unit", BaseUnit.GRAM, 0.0, true);

        // Act
        var savedResult = unitFacade.save(newUnit);

        // Assert
        assertInstanceOf(Result.Error.class, savedResult);
        assertFalse(((Result.Error<UnitModel, List<String>>) savedResult).error().isEmpty());
    }

    @Test
    public void testUpdateUnit() {
        // Arrange
        var originalUnit = new UnitModel("Original Unit", BaseUnit.GRAM, 1.0, true);
        var savedResult = unitFacade.save(originalUnit);
        assertInstanceOf(Result.Success.class, savedResult);
        var savedUnit = ((Result.Success<UnitModel, List<String>>) savedResult).result();

        // Act
        var updatedUnit = new UnitModel(savedUnit.id(), "Updated Unit", BaseUnit.MILLILITER, 2.0, true);
        var updateResult = unitFacade.update(updatedUnit);

        // Assert
        assertInstanceOf(Result.Success.class, updateResult);
        var result = ((Result.Success<UnitModel, List<String>>) updateResult).result();
        assertNotNull(result);
        assertEquals("Updated Unit", result.name());
        assertEquals(BaseUnit.MILLILITER, result.baseUnit());
        assertEquals(2.0, result.quantityBaseUnit());
    }

    @Test
    public void testGetAllWhenEmpty() {
        // Act
        var allResult = unitFacade.getAll();

        // Assert
        assertInstanceOf(Result.Success.class, allResult);
        var allUnits = ((Result.Success<List<UnitModel>, String>) allResult).result();
        assertNotNull(allUnits);
        assertTrue(allUnits.isEmpty());
    }

    @Test
    public void testAddUnitWithSpecialCharactersInName() {
        // Arrange
        var specialUnit = new UnitModel("Special@#Unit!", BaseUnit.GRAM, 1.0, true);

        // Act
        var savedResult = unitFacade.save(specialUnit);

        // Assert
        assertInstanceOf(Result.Success.class, savedResult);
        var savedUnit = ((Result.Success<UnitModel, List<String>>) savedResult).result();
        assertNotNull(savedUnit);
        assertEquals("Special@#Unit!", savedUnit.name());
        assertEquals(BaseUnit.GRAM, savedUnit.baseUnit());
        assertEquals(1.0, savedUnit.quantityBaseUnit());
    }
}
