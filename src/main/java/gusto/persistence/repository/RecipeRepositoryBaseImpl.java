package gusto.persistence.repository;

import com.github.sviperll.result4j.Result;
import gusto.common.utils.Error;
import gusto.common.utils.logger.interfaces.Logger;
import gusto.persistence.database.interfaces.DbContext;
import gusto.persistence.entities.RecipeEntity;
import gusto.persistence.repository.interfaces.RecipeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Repository
public class RecipeRepositoryBaseImpl extends RepositoryBase implements RecipeRepository {

    @Autowired
    public RecipeRepositoryBaseImpl(DbContext dbContext, Logger logger) {
        super(dbContext, logger);
    }

    @Override
    public Result<RecipeEntity, Error> add(RecipeEntity recipe) {
        final String sql = "INSERT INTO recipes (name, description, category_id, instructions, portions, preparation_time, last_change) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = dbContext.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, recipe.name());
            stmt.setString(2, recipe.description());
            stmt.setInt(3, recipe.categoryId());
            stmt.setString(4, recipe.instructions());
            stmt.setInt(5, recipe.portions());
            stmt.setInt(6, recipe.preparationTime());
            stmt.setTimestamp(7, Timestamp.valueOf(LocalDateTime.now()));

            if (!WasOperationSuccessful(stmt.executeUpdate())) {
                return logAndReturnError(new Error(new Exception("No rows were inserted.")));
            }

            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    int generatedId = generatedKeys.getInt(1);
                    return Result.success(new RecipeEntity(generatedId, recipe.name(), recipe.description(), recipe.recipeIngredients(), recipe.category(), recipe.categoryId(), recipe.instructions(), recipe.portions(), recipe.preparationTime(), LocalDateTime.now()));
                }
                return logAndReturnError(new Error(new Exception("Insert succeeded, but no ID was obtained.")));
            }
        } catch (SQLException e) {
            return logAndReturnError(new Error(e));
        }
    }

    @Override
    public Result<RecipeEntity, Error> update(RecipeEntity recipe) {
        final String sql = "UPDATE recipes SET name = ?, description = ?, category_id = ?, instructions = ?, portions = ?, preparation_time = ? WHERE id = ?";

        try (Connection conn = dbContext.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, recipe.name());
            stmt.setString(2, recipe.description());
            stmt.setInt(3, recipe.categoryId());
            stmt.setString(4, recipe.instructions());
            stmt.setInt(5, recipe.portions());
            stmt.setInt(6, recipe.preparationTime());
            stmt.setInt(7, recipe.id());

            if (!WasOperationSuccessful(stmt.executeUpdate())) {
                return logAndReturnError(new Error(new Exception("Update failed, no recipe found with the given ID.")));
            }

            return Result.success(recipe);
        } catch (SQLException e) {
            return logAndReturnError(new Error(e));
        }
    }

    @Override
    public Result<Void, Error> delete(int id) {
        final String sql = "DELETE FROM recipes WHERE id = ?";

        try (Connection conn = dbContext.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);

            if (!WasOperationSuccessful(stmt.executeUpdate())) {
                return logAndReturnError(new Error(new Exception("No recipe found with the given ID.")));
            }

            return Result.success(null);
        } catch (SQLException e) {
            return logAndReturnError(new Error(e));
        }
    }

    @Override
    public Result<RecipeEntity, Error> getById(int id) {
        final String sql = "SELECT * FROM recipes WHERE id = ?";

        try (Connection conn = dbContext.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (!rs.next()) {
                return logAndReturnError(new Error(new Exception(String.format("Recipe with id %d not found.", id))));
            }

            return Result.success(mapRowToRecipe(rs));
        } catch (SQLException e) {
            return logAndReturnError(new Error(e));
        }
    }

    @Override
    public Result<List<RecipeEntity>, Error> getAll() {
        final String sql = "SELECT * FROM recipes";
        List<RecipeEntity> recipes = new ArrayList<>();

        try (Connection conn = dbContext.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                recipes.add(mapRowToRecipe(rs));
            }

            return Result.success(recipes);
        } catch (SQLException e) {
            return logAndReturnError(new Error(e));
        }
    }

    @Override
    public Result<RecipeEntity, Error> getByName(String name) {
        final String sql = "SELECT * FROM recipes WHERE name = ?";

        try (Connection conn = dbContext.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, name);
            ResultSet rs = stmt.executeQuery();

            if (!rs.next()) {
                return new Result.Error<>(new Error(new Exception(String.format("Recipe with name '%s' not found.", name))));
            }

            return Result.success(mapRowToRecipe(rs));
        } catch (SQLException e) {
            return logAndReturnError(new Error(e));
        }
    }

    @Override
    public Result<List<RecipeEntity>, Error> getAllByCategoryId(int categoryId) {
        final String sql = "SELECT * FROM recipes WHERE category_id = ?";

        List<RecipeEntity> recipes = new ArrayList<>();

        try (Connection conn = dbContext.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, categoryId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    recipes.add(mapRowToRecipe(rs));
                }
            }

            return Result.success(recipes);
        } catch (SQLException e) {
            return logAndReturnError(new Error(e));
        }
    }

    private RecipeEntity mapRowToRecipe(ResultSet rs) throws SQLException {
        return new RecipeEntity(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getString("description"),
                null,
                null,
                rs.getInt("category_id"),
                rs.getString("instructions"),
                rs.getInt("portions"),
                rs.getInt("preparation_time"),
                rs.getTimestamp("last_change") != null ? rs.getTimestamp("last_change").toLocalDateTime() : null
        );
    }
}
