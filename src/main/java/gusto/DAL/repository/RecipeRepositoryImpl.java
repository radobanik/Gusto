package gusto.DAL.repository;

import com.github.sviperll.result4j.Result;
import gusto.COMMON.utils.error_message_formatter.ErrorMessageFormatter;
import gusto.DAL.database.interfaces.DbContext;
import gusto.DAL.entities.CategoryEntity;
import gusto.DAL.entities.IngredientEntity;
import gusto.DAL.entities.RecipeEntity;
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
            stmt.setString(1, recipe.name());
            stmt.setString(2, recipe.description());
            stmt.setInt(3, recipe.category().id());
            stmt.setString(4, recipe.instructions());
            stmt.setInt(5, recipe.portions());
            stmt.setInt(6, recipe.preparationTime());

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
            stmt.setString(1, recipe.name());
            stmt.setString(2, recipe.description());
            stmt.setInt(3, recipe.category().id());
            stmt.setString(4, recipe.instructions());
            stmt.setInt(5, recipe.portions());
            stmt.setInt(6, recipe.preparationTime());
            stmt.setInt(7, recipe.id());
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
            stmt.setInt(1, category.id());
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
            stmt.setInt(1, ingredient.id());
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

        var categoryEntityResult = new CategoryRepositoryImpl(dbContext).getById(rs.getInt("category_id"));

        var categoryEntity = categoryEntityResult instanceof Result.Success<CategoryEntity, String> success ? success.result() : null;

        return new RecipeEntity(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getString("description"),
                ingredients,
                categoryEntity,
                rs.getString("instructions"),
                rs.getInt("portions"),
                rs.getInt("preparation_time"),
                rs.getTimestamp("last_change") != null ? rs.getTimestamp("last_change").toLocalDateTime() : null
        );
    }
}
