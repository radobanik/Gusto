package gusto.DAL.repository;

import gusto.DAL.database.H2DbContext;
import gusto.DAL.entity.Ingredient;
import gusto.DAL.entity.Unit;
import gusto.DAL.repository.interfaces.IngredientRepository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class IngredientRepositoryImpl implements IngredientRepository {

    public IngredientRepositoryImpl() {

    }

    @Override
    public void add(Ingredient entity) {
        String insertSql = "INSERT INTO ingredients (name, quantity, unit_id) VALUES (?, ?, ?)";

        try (Connection conn = H2DbContext.getConnection();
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
    public void update(Ingredient entity) {
        String updateSql = "UPDATE ingredients SET name = ?, quantity = ?, unit_id = ? WHERE id = ?";

        try (Connection conn = H2DbContext.getConnection();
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

        try (Connection conn = H2DbContext.getConnection();
             PreparedStatement stmt = conn.prepareStatement(deleteSql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public Ingredient getById(int id) {
        String selectSql = "SELECT * FROM ingredients WHERE id = ?";
        Ingredient ingredient = null;

        try (Connection conn = H2DbContext.getConnection();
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
    public List<Ingredient> getAll() {
        String query = "SELECT * FROM ingredients";
        List<Ingredient> ingredients = new ArrayList<>();

        try (Connection conn = H2DbContext.getConnection();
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
    public List<Ingredient> getByName(String name) {
        String query = "SELECT * FROM ingredients WHERE name = ?";
        List<Ingredient> ingredients = new ArrayList<>();

        try (Connection conn = H2DbContext.getConnection();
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
    public List<Ingredient> getByUnit(Unit unit) {
        String query = "SELECT * FROM ingredients WHERE unit_id = ?";
        List<Ingredient> ingredients = new ArrayList<>();

        try (Connection conn = H2DbContext.getConnection();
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

    private Ingredient mapResultSetToIngredient(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String name = rs.getString("name");
        double quantity = rs.getDouble("quantity");

        // Assuming UnitRepositoryImpl exists to fetch Unit data by ID
        Unit unit = new UnitRepositoryImpl().getById(rs.getInt("unit_id"));

        return new Ingredient(id, name, quantity, unit);
    }
}
