package gusto.DAL.repository;

import gusto.COMMON.enums.BaseUnit;
import gusto.DAL.database.H2DbContext;
import gusto.DAL.database.interfaces.DbContext;
import gusto.DAL.entity.UnitEntity;

import gusto.DAL.repository.interfaces.UnitRepository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UnitRepositoryImpl implements UnitRepository {

    private final DbContext dbContext;

    public UnitRepositoryImpl(DbContext dbContext) {
        this.dbContext = dbContext;
    }

    @Override
    public void add(UnitEntity unit) {
        String insertSql = "INSERT INTO units (name, base_unit, quantity_base_unit) VALUES (?, ?, ?)";
        try (Connection conn = dbContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(insertSql)) {
            stmt.setString(1, unit.getName());
            stmt.setString(2, unit.getBaseUnit().toString());
            stmt.setDouble(3, unit.getQuantityBaseUnit());
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void update(UnitEntity unit) {
        String updateSql = "UPDATE units SET name = ?, base_unit = ?, quantity_base_unit = ? WHERE id = ?";
        try (Connection conn = dbContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(updateSql)) {
            stmt.setString(1, unit.getName());
            stmt.setString(2, unit.getBaseUnit().toString());
            stmt.setDouble(3, unit.getQuantityBaseUnit());
            stmt.setInt(4, unit.getId());
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void delete(int id) {
        String deleteSql = "DELETE FROM units WHERE id = ?";
        try (Connection conn = dbContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(deleteSql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public UnitEntity getById(int id) {
        String selectSql = "SELECT * FROM units WHERE id = ?";
        UnitEntity unit = null;
        try (Connection conn = dbContext.getConnection(); PreparedStatement stmt = conn.prepareStatement(selectSql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                unit = new UnitEntity(
                        rs.getInt("id"),
                        rs.getString("name"),
                        BaseUnit.valueOf(rs.getString("base_unit")),
                        rs.getDouble("quantity_base_unit")
                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return unit;
    }

    @Override
    public List<UnitEntity> getAll() {
        String query = "SELECT * FROM units";
        List<UnitEntity> units = new ArrayList<>();
        try (Connection conn = dbContext.getConnection(); Statement stmt = conn.createStatement()) {
            ResultSet rs = stmt.executeQuery(query);
            while (rs.next()) {
                UnitEntity unit = new UnitEntity(
                        rs.getInt("id"),
                        rs.getString("name"),
                        BaseUnit.valueOf(rs.getString("base_unit")),
                        rs.getDouble("quantity_base_unit")
                );
                units.add(unit);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return units;
    }

    @Override
    public List<UnitEntity> getAllDerivedFromGrams() {
        String query = "SELECT * FROM units WHERE base_unit = 'GRAM'";
        List<UnitEntity> units = new ArrayList<>();
        try (Connection conn = dbContext.getConnection(); Statement stmt = conn.createStatement()) {
            ResultSet rs = stmt.executeQuery(query);
            while (rs.next()) {
                UnitEntity unit = new UnitEntity(
                        rs.getInt("id"),
                        rs.getString("name"),
                        BaseUnit.valueOf(rs.getString("base_unit")),
                        rs.getDouble("quantity_base_unit")
                );
                units.add(unit);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return units;
    }

    @Override
    public List<UnitEntity> getAllDerivedFromMilliliter() {
        String query = "SELECT * FROM units WHERE base_unit = 'MILLILITER'";
        List<UnitEntity> units = new ArrayList<>();
        try (Connection conn = dbContext.getConnection(); Statement stmt = conn.createStatement()) {
            ResultSet rs = stmt.executeQuery(query);
            while (rs.next()) {
                UnitEntity unit = new UnitEntity(
                        rs.getInt("id"),
                        rs.getString("name"),
                        BaseUnit.valueOf(rs.getString("base_unit")),
                        rs.getDouble("quantity_base_unit")
                );
                units.add(unit);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return units;
    }
}
