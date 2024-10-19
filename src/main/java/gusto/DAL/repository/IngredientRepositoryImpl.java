package gusto.DAL.repository;

import gusto.DAL.database.interfaces.DbContext;
import gusto.DAL.entity.IngredientEntity;
import gusto.DAL.entity.UnitEntity;
import gusto.DAL.repository.interfaces.IngredientRepository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class IngredientRepositoryImpl implements IngredientRepository {

    private final DbContext dbContext; // Store the DbContext

    // Constructor accepts DbContext
    public IngredientRepositoryImpl(DbContext dbContext) {
        this.dbContext = dbContext;
    }

    @Override
    public void add(IngredientEntity entity) {
        String insertSql = "INSERT INTO ingredients (name, quantity, unit_id) VALUES (?, ?, ?)";

        try (Connection conn = dbContext.getConnection(); // Use the injected DbContext
             PreparedStatement stmt = conn.prepareStatement(insertSql)) {
            stmt.setString(1, entity.getName());
            stmt.setDouble(2, entity.getQuantity());
            stmt.setInt(3, entity.getUnit().getId());
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void update(IngredientEntity entity) {
        String updateSql = "UPDATE ingredients SET name = ?, quantity = ?, unit_id = ? WHERE id = ?";

        try (Connection conn = dbContext.getConnection();
             PreparedStatement stmt = conn.prepareStatement(updateSql)) {
            stmt.setString(1, entity.getName());
            stmt.setDouble(2, entity.getQuantity());
            stmt.setInt(3, entity.getUnit().getId());
            stmt.setInt(4, entity.getId());
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void delete(int id) {
        String deleteSql = "DELETE FROM ingredients WHERE id = ?";

        try (Connection conn = dbContext.getConnection();
             PreparedStatement stmt = conn.prepareStatement(deleteSql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public IngredientEntity getById(int id) {
        String selectSql = "SELECT * FROM ingredients WHERE id = ?";
        IngredientEntity ingredient = null;

        try (Connection conn = dbContext.getConnection();
             PreparedStatement stmt = conn.prepareStatement(selectSql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                ingredient = mapResultSetToIngredient(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return ingredient;
    }

    @Override
    public List<IngredientEntity> getAll() {
        String query = "SELECT * FROM ingredients";
        List<IngredientEntity> ingredients = new ArrayList<>();

        try (Connection conn = dbContext.getConnection();
             Statement stmt = conn.createStatement()) {
            ResultSet rs = stmt.executeQuery(query);
            while (rs.next()) {
                ingredients.add(mapResultSetToIngredient(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return ingredients;
    }

    @Override
    public List<IngredientEntity> getByName(String name) {
        String query = "SELECT * FROM ingredients WHERE name = ?";
        List<IngredientEntity> ingredients = new ArrayList<>();

        try (Connection conn = dbContext.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, name);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                ingredients.add(mapResultSetToIngredient(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return ingredients;
    }

    @Override
    public List<IngredientEntity> getByUnit(UnitEntity unit) {
        String query = "SELECT * FROM ingredients WHERE unit_id = ?";
        List<IngredientEntity> ingredients = new ArrayList<>();

        try (Connection conn = dbContext.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, unit.getId());
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                ingredients.add(mapResultSetToIngredient(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return ingredients;
    }

    private IngredientEntity mapResultSetToIngredient(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String name = rs.getString("name");
        double quantity = rs.getDouble("quantity");

        // Assuming UnitRepositoryImpl exists to fetch Unit data by ID
        UnitEntity unit = new UnitRepositoryImpl().getById(rs.getInt("unit_id"));

        return new IngredientEntity(id, name, quantity, unit);
    }
}
