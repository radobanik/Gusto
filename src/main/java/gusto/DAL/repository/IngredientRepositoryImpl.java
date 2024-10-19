package gusto.DAL.repository;

import gusto.DAL.database.interfaces.DbContext;
import gusto.DAL.entity.IngredientEntity;
import gusto.DAL.repository.interfaces.IngredientRepository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class IngredientRepositoryImpl implements IngredientRepository {
    private final DbContext dbContext;

    public IngredientRepositoryImpl(DbContext dbContext) {
        this.dbContext = dbContext;
    }

    @Override
    public void add(IngredientEntity ingredient) {
        String insertSql = "INSERT INTO ingredients (name, kcal) VALUES (?, ?)";
        try (Connection conn = dbContext.getConnection();
             PreparedStatement stmt = conn.prepareStatement(insertSql)) {
            stmt.setString(1, ingredient.getName());
            stmt.setInt(2, ingredient.getKcal());
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void update(IngredientEntity ingredient) {
        String updateSql = "UPDATE ingredients SET name = ?, kcal = ? WHERE id = ?";
        try (Connection conn = dbContext.getConnection();
             PreparedStatement stmt = conn.prepareStatement(updateSql)) {
            stmt.setString(1, ingredient.getName());
            stmt.setInt(2, ingredient.getKcal());
            stmt.setInt(3, ingredient.getId());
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
                ingredient = new IngredientEntity(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getInt("kcal")
                );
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
                IngredientEntity ingredient = new IngredientEntity(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getInt("kcal")
                );
                ingredients.add(ingredient);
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
                IngredientEntity ingredient = new IngredientEntity(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getInt("kcal")
                );
                ingredients.add(ingredient);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return ingredients;
    }

    @Override
    public List<IngredientEntity> getByRecipe(int recipeId) {
        String query = "SELECT i.* FROM ingredients i " +
                       "JOIN recipe_ingredients ri ON i.id = ri.ingredient_id " +
                       "WHERE ri.recipe_id = ?";
        List<IngredientEntity> ingredients = new ArrayList<>();

        try (Connection conn = dbContext.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, recipeId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                IngredientEntity ingredient = new IngredientEntity(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getInt("kcal")
                );
                ingredients.add(ingredient);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return ingredients;
    }
}
