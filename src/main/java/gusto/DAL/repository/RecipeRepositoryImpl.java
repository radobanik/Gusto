package gusto.DAL.repository;

import gusto.DAL.database.interfaces.DbContext;
import gusto.DAL.entity.RecipeEntity;
import gusto.DAL.entity.CategoryEntity;
import gusto.DAL.entity.IngredientEntity;
import gusto.DAL.entity.RecipeIngredientEntity;
import gusto.DAL.repository.interfaces.RecipeRepository;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class RecipeRepositoryImpl implements RecipeRepository {
    private final DbContext dbContext;

    public RecipeRepositoryImpl(DbContext dbContext) {
        this.dbContext = dbContext;
    }

    @Override
    public void add(RecipeEntity recipe) {
        String sql = "INSERT INTO recipes (name, description, category_id, instructions, portions, preparation_time, last_change) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = dbContext.getConnection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, recipe.getName());
            stmt.setString(2, recipe.getDescription());
            stmt.setInt(3, recipe.getCategory().getId());
            stmt.setString(4, recipe.getInstructions());
            stmt.setInt(5, recipe.getPortions());
            stmt.setInt(6, recipe.getPreparationTime());

            Timestamp timestamp = Timestamp.valueOf(LocalDateTime.now());
            stmt.setTimestamp(7, timestamp);

            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Error while adding recipe", e);
        }
    }

    @Override
    public void update(RecipeEntity recipe) {
        String sql = "UPDATE recipes SET name = ?, description = ?, category_id = ?, instructions = ?, portions = ?, preparation_time = ? WHERE id = ?";
        try (PreparedStatement stmt = dbContext.getConnection().prepareStatement(sql)) {
            stmt.setString(1, recipe.getName());
            stmt.setString(2, recipe.getDescription());
            stmt.setInt(3, recipe.getCategory().getId());
            stmt.setString(4, recipe.getInstructions());
            stmt.setInt(5, recipe.getPortions());
            stmt.setInt(6, recipe.getPreparationTime());
            stmt.setInt(7, recipe.getId());
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error while updating recipe", e);
        }
    }

    @Override
    public void delete(int id) {
        String sql = "DELETE FROM recipes WHERE id = ?";
        try (PreparedStatement stmt = dbContext.getConnection().prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error while deleting recipe", e);
        }
    }

    @Override
    public RecipeEntity getById(int id) {
        String sql = "SELECT * FROM recipes WHERE id = ?";
        try (PreparedStatement stmt = dbContext.getConnection().prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return mapRowToRecipe(rs);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error while finding recipe by id", e);
        }
        return null;
    }

    @Override
    public List<RecipeEntity> getAll() {
        List<RecipeEntity> recipes = new ArrayList<>();
        String sql = "SELECT * FROM recipes";
        try (PreparedStatement stmt = dbContext.getConnection().prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                recipes.add(mapRowToRecipe(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error while finding all recipes", e);
        }
        return recipes;
    }

    @Override
    public List<RecipeEntity> getByName(String name) {
        List<RecipeEntity> recipes = new ArrayList<>();
        String sql = "SELECT * FROM recipes WHERE name ILIKE ?";
        try (PreparedStatement stmt = dbContext.getConnection().prepareStatement(sql)) {
            stmt.setString(1, "%" + name + "%"); // Use wildcard for partial match
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                recipes.add(mapRowToRecipe(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error while finding recipes by name", e);
        }
        return recipes;
    }

    @Override
    public List<RecipeEntity> getByCategory(CategoryEntity category) {
        List<RecipeEntity> recipes = new ArrayList<>();
        String sql = "SELECT * FROM recipes WHERE category_id = ?";
        try (PreparedStatement stmt = dbContext.getConnection().prepareStatement(sql)) {
            stmt.setInt(1, category.getId());
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                recipes.add(mapRowToRecipe(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error while finding recipes by category", e);
        }
        return recipes;
    }

    @Override
    public List<RecipeEntity> getByIngredient(IngredientEntity ingredient) {
        List<RecipeEntity> recipes = new ArrayList<>();
        String sql = "SELECT r.* FROM recipes r " +
                     "JOIN recipe_ingredients ri ON r.id = ri.recipe_id " +
                     "WHERE ri.ingredient_id = ?";
        try (PreparedStatement stmt = dbContext.getConnection().prepareStatement(sql)) {
            stmt.setInt(1, ingredient.getId());
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                recipes.add(mapRowToRecipe(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error while finding recipes by ingredient", e);
        }
        return recipes;
    }

    private RecipeEntity mapRowToRecipe(ResultSet rs) throws SQLException {
        var ingredients = new IngredientRepositoryImpl(dbContext).getByRecipe(rs.getInt("id"));
        var category = new CategoryRepositoryImpl(dbContext).getById(rs.getInt("category_id"));

        RecipeEntity recipe = new RecipeEntity(
                rs.getInt("id"),
                rs.getString("name"),
                ingredients,
                category,
                rs.getString("instructions"),
                rs.getInt("portions"),
                rs.getInt("preparation_time")
        );
        recipe.setDescription(rs.getString("description"));
        recipe.setLastChange(rs.getTimestamp("last_change") != null ? rs.getTimestamp("last_change").toLocalDateTime() : null);
        return recipe;
    }
}
