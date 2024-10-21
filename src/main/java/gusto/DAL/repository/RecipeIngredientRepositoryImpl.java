package gusto.DAL.repository;

import gusto.DAL.database.interfaces.DbContext;
import gusto.DAL.entity.RecipeIngredientEntity;
import gusto.DAL.repository.interfaces.RecipeIngredientRepository;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class RecipeIngredientRepositoryImpl implements RecipeIngredientRepository {
    private final DbContext dbContext;

    public RecipeIngredientRepositoryImpl(DbContext dbContext) {
        this.dbContext = dbContext;
    }

    @Override
    public void add(RecipeIngredientEntity entity) {
        String sql = "INSERT INTO recipe_ingredients (ingredient_id, recipe_id, quantity, unit_id) VALUES (?, ?, ?, ?)";
        try (PreparedStatement stmt = dbContext.getConnection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, entity.getIngredient().getId());
            stmt.setInt(2, entity.getRecipe().getId());
            stmt.setDouble(3, entity.getQuantity());
            stmt.setInt(4, entity.getUnit().getId());

            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error while adding recipe ingredient", e);
        }
    }

    @Override
    public void update(RecipeIngredientEntity entity) {
        String sql = "UPDATE recipe_ingredients SET ingredient_id = ?, recipe_id = ?, quantity = ?, unit_id = ? WHERE id = ?";
        try (PreparedStatement stmt = dbContext.getConnection().prepareStatement(sql)) {
            stmt.setInt(1, entity.getIngredient().getId());
            stmt.setInt(2, entity.getRecipe().getId());
            stmt.setDouble(3, entity.getQuantity());
            stmt.setInt(4, entity.getUnit().getId());
            stmt.setInt(5, entity.getId());

            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error while updating recipe ingredient", e);
        }
    }

    @Override
    public void delete(int id) {
        String sql = "DELETE FROM recipe_ingredients WHERE id = ?";
        try (PreparedStatement stmt = dbContext.getConnection().prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error while deleting recipe ingredient", e);
        }
    }

    @Override
    public RecipeIngredientEntity getById(int id) {
        String sql = "SELECT * FROM recipe_ingredients WHERE id = ?";
        try (PreparedStatement stmt = dbContext.getConnection().prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                var ingredient = new IngredientRepositoryImpl(dbContext).getById(rs.getInt("ingredient_id"));
                var recipe = new RecipeRepositoryImpl(dbContext).getById(rs.getInt("recipe_id"));
                var unit = new UnitRepositoryImpl(dbContext).getById(rs.getInt("unit_id"));
                double quantity = rs.getDouble("quantity");
                return new RecipeIngredientEntity(id, ingredient, recipe, quantity, unit);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error while getting recipe ingredient by ID", e);
        }
        return null;
    }

    @Override
    public List<RecipeIngredientEntity> getAll() {
        List<RecipeIngredientEntity> ingredients = new ArrayList<>();
        String sql = "SELECT * FROM recipe_ingredients";
        try (PreparedStatement stmt = dbContext.getConnection().prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                var ingredient = new IngredientRepositoryImpl(dbContext).getById(rs.getInt("ingredient_id"));
                var recipe = new RecipeRepositoryImpl(dbContext).getById(rs.getInt("recipe_id"));
                var unit = new UnitRepositoryImpl(dbContext).getById(rs.getInt("unit_id"));
                double quantity = rs.getDouble("quantity");
                RecipeIngredientEntity recipeIngredient = new RecipeIngredientEntity(rs.getInt("id"), ingredient, recipe, quantity, unit);
                ingredients.add(recipeIngredient);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error while getting all recipe ingredients", e);
        }
        return ingredients;
    }
}
