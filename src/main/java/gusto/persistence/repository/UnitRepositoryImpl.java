package gusto.persistence.repository;

import com.github.sviperll.result4j.Result;
import gusto.common.enums.BaseUnit;
import gusto.common.utils.error_message_formatter.ErrorMessageFormatter;
import gusto.persistence.database.interfaces.DbContext;
import gusto.persistence.entities.UnitEntity;
import gusto.persistence.repository.interfaces.UnitRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

@Repository
public class UnitRepositoryImpl extends BaseRepository implements UnitRepository {

    private final DbContext dbContext;

    @Autowired
    public UnitRepositoryImpl(DbContext dbContext) {
        this.dbContext = dbContext;
    }

    @Override
    public Result<UnitEntity, String> add(UnitEntity unit) {
        final String insertSql = "INSERT INTO units (name, base_unit, quantity_base_unit, is_base) VALUES (?, ?, ?, ?)";
        try (Connection conn = dbContext.getConnection();
             PreparedStatement stmt = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, unit.name());
            stmt.setString(2, unit.baseUnit().toString());
            stmt.setDouble(3, unit.quantityBaseUnit());
            stmt.setBoolean(4, unit.isBaseUnit());

            if (!WasOperationSuccessful(stmt.executeUpdate())) {
                return Result.error(ErrorMessageFormatter.formatError("No rows were inserted."));
            }

            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    var generatedId = generatedKeys.getInt(1);
                    return Result.success(new UnitEntity(generatedId, unit.name(), unit.baseUnit(), unit.quantityBaseUnit(), unit.isBaseUnit()));
                } else {
                    return Result.error(ErrorMessageFormatter.formatError("Insert succeeded, but no ID was obtained."));
                }
            }
        } catch (SQLException e) {
            return Result.error(ErrorMessageFormatter.formatError(String.format("Database error: %s", e.getMessage())));
        }
    }

    @Override
    public Result<UnitEntity, String> update(UnitEntity unit) {
        final String updateSql = "UPDATE units SET name = ?, base_unit = ?, quantity_base_unit = ? WHERE id = ?";
        try (Connection conn = dbContext.getConnection();
             PreparedStatement stmt = conn.prepareStatement(updateSql)) {

            stmt.setString(1, unit.name());
            stmt.setString(2, unit.baseUnit().toString());
            stmt.setDouble(3, unit.quantityBaseUnit());
            stmt.setInt(4, unit.id());

            if (!WasOperationSuccessful(stmt.executeUpdate())) {
                return Result.error(ErrorMessageFormatter.formatError("Update failed, no unit found with the given ID."));
            }

            return Result.success(new UnitEntity(unit.id(), unit.name(), unit.baseUnit(), unit.quantityBaseUnit(), unit.isBaseUnit()));
        } catch (SQLException e) {
            return Result.error(ErrorMessageFormatter.formatError(String.format("Database error: %s", e.getMessage())));
        }
    }

    @Override
    public Result<Void, String> delete(int id) {
        final String deleteSql = "DELETE FROM units WHERE id = ?";
        try (Connection conn = dbContext.getConnection();
             PreparedStatement stmt = conn.prepareStatement(deleteSql)) {

            stmt.setInt(1, id);

            if (!WasOperationSuccessful(stmt.executeUpdate())) {
                return Result.error(ErrorMessageFormatter.formatError("No unit found with the given ID."));
            }

            return Result.success(null);
        } catch (SQLException e) {
            return Result.error(ErrorMessageFormatter.formatError(String.format("Database error: %s", e.getMessage())));
        }
    }

    @Override
    public Result<UnitEntity, String> getById(int id) {
        final String selectSql = "SELECT * FROM units WHERE id = ?";
        try (Connection conn = dbContext.getConnection();
             PreparedStatement stmt = conn.prepareStatement(selectSql)) {

            stmt.setInt(1, id);

            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return Result.success(new UnitEntity(
                        rs.getInt("id"),
                        rs.getString("name"),
                        BaseUnit.valueOf(rs.getString("base_unit")),
                        rs.getDouble("quantity_base_unit"),
                        rs.getBoolean("is_base")
                ));
            } else {
                return Result.error(ErrorMessageFormatter.formatError(String.format("Unit with id %d not found.", id)));
            }
        } catch (SQLException e) {
            return Result.error(ErrorMessageFormatter.formatError(String.format("Database error: %s", e.getMessage())));
        }
    }

    @Override
    public Result<List<UnitEntity>, String> getAll() {
        final String query = "SELECT * FROM units";

        try (Connection conn = dbContext.getConnection();
             Statement stmt = conn.createStatement()) {

            ResultSet rs = stmt.executeQuery(query);

            List<UnitEntity> units = new ArrayList<>();

            while (rs.next()) {
                UnitEntity unit = new UnitEntity(
                        rs.getInt("id"),
                        rs.getString("name"),
                        BaseUnit.valueOf(rs.getString("base_unit")),
                        rs.getDouble("quantity_base_unit"),
                        rs.getBoolean("is_base")
                );
                units.add(unit);
            }

            return Result.success(units);
        } catch (SQLException e) {
            return Result.error(ErrorMessageFormatter.formatError(String.format("Database error: %s", e.getMessage())));
        }
    }

    @Override
    public Result<UnitEntity, String> getByName(String name) {
        final String selectSql = "SELECT * FROM units WHERE name = ?";
        try (Connection conn = dbContext.getConnection();
             PreparedStatement stmt = conn.prepareStatement(selectSql)) {

            stmt.setString(1, name);

            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return Result.success(new UnitEntity(
                        rs.getInt("id"),
                        rs.getString("name"),
                        BaseUnit.valueOf(rs.getString("base_unit")),
                        rs.getDouble("quantity_base_unit"),
                        rs.getBoolean("is_base")
                ));
            } else {
                return Result.error(ErrorMessageFormatter.formatError(String.format("Unit with name '%s' not found.", name)));
            }
        } catch (SQLException e) {
            return Result.error(ErrorMessageFormatter.formatError(String.format("Database error: %s", e.getMessage())));
        }
    }

    @Override
    public Result<List<UnitEntity>, String> getAllDerivedFromGrams() {
        return getAllByBaseUnit(BaseUnit.GRAM.name());
    }

    @Override
    public Result<List<UnitEntity>, String> getAllDerivedFromMilliliter() {
        return getAllByBaseUnit(BaseUnit.MILLILITER.name());
    }

    private Result<List<UnitEntity>, String> getAllByBaseUnit(String baseUnit) {
        final String query = "SELECT * FROM units WHERE base_unit = ?";
        List<UnitEntity> units = new ArrayList<>();

        try (Connection conn = dbContext.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, baseUnit);

            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                UnitEntity unit = new UnitEntity(
                        rs.getInt("id"),
                        rs.getString("name"),
                        BaseUnit.valueOf(rs.getString("base_unit")),
                        rs.getDouble("quantity_base_unit"),
                        rs.getBoolean("is_base")
                );
                units.add(unit);
            }

            return Result.success(units);
        } catch (SQLException e) {
            return Result.error(ErrorMessageFormatter.formatError(String.format("Database error: %s", e.getMessage())));
        }
    }
}
