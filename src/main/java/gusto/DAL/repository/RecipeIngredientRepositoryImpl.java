package gusto.DAL.repository;

import com.github.sviperll.result4j.Result;
import gusto.COMMON.utils.error_message_formatter.ErrorMessageFormatter;
import gusto.DAL.database.interfaces.DbContext;
import gusto.DAL.entities.RecipeIngredientEntity;
import gusto.DAL.repository.interfaces.RecipeIngredientRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

@Repository
public class RecipeIngredientRepositoryImpl extends BaseRepository implements RecipeIngredientRepository {
    private final DbContext dbContext;

    @Autowired
    public RecipeIngredientRepositoryImpl(DbContext dbContext) {
        this.dbContext = dbContext;
    }

    @Override
    public Result<RecipeIngredientEntity, String> add(RecipeIngredientEntity entity) {
        final String sql = "INSERT INTO recipe_ingredients (ingredient_id, recipe_id, quantity, unit_id) VALUES (?, ?, ?, ?)";

        try (Connection conn = dbContext.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, entity.ingredientId());
            stmt.setInt(2, entity.recipeId());
            stmt.setDouble(3, entity.quantity());
            stmt.setInt(4, entity.unitId());

            if (!WasOperationSuccessful(stmt.executeUpdate())) {
                return Result.error(ErrorMessageFormatter.formatError("No rows were inserted."));
            }

            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    int generatedId = generatedKeys.getInt(1);
                    return Result.success(new RecipeIngredientEntity(generatedId, entity.ingredient(), entity.ingredientId(), entity.recipe(), entity.recipeId(), entity.quantity(), entity.unit(), entity.unitId()));
                } else {
                    return Result.error(ErrorMessageFormatter.formatError("Insert succeeded, but no ID was obtained."));
                }
            }
        } catch (SQLException e) {
            return Result.error(ErrorMessageFormatter.formatError(String.format("Database error: %s", e.getMessage())));
        }
    }

    @Override
    public Result<RecipeIngredientEntity, String> update(RecipeIngredientEntity entity) {
        final String sql = "UPDATE recipe_ingredients SET ingredient_id = ?, recipe_id = ?, quantity = ?, unit_id = ? WHERE id = ?";

        try (Connection conn = dbContext.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, entity.ingredientId());
            stmt.setInt(2, entity.recipeId());
            stmt.setDouble(3, entity.quantity());
            stmt.setInt(4, entity.unitId());
            stmt.setInt(5, entity.id());

            if (!WasOperationSuccessful(stmt.executeUpdate())) {
                return Result.error(ErrorMessageFormatter.formatError("Update failed, no recipe ingredient found with the given ID."));
            }

            return Result.success(entity);
        } catch (SQLException e) {
            return Result.error(ErrorMessageFormatter.formatError(String.format("Database error: %s", e.getMessage())));
        }
    }

    @Override
    public Result<Void, String> delete(int id) {
        final String sql = "DELETE FROM recipe_ingredients WHERE id = ?";

        try (Connection conn = dbContext.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);

            if (!WasOperationSuccessful(stmt.executeUpdate())) {
                return Result.error(ErrorMessageFormatter.formatError("No recipe ingredient found with the given ID."));
            }

            return Result.success(null);
        } catch (SQLException e) {
            return Result.error(ErrorMessageFormatter.formatError(String.format("Database error: %s", e.getMessage())));
        }
    }

    @Override
    public Result<RecipeIngredientEntity, String> getById(int id) {
        final String sql = "SELECT * FROM recipe_ingredients WHERE id = ?";

        try (Connection conn = dbContext.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                RecipeIngredientEntity recipeIngredient = new RecipeIngredientEntity(id, null, rs.getInt("ingredient_id"), null, rs.getInt("recipe_id"), rs.getDouble("quantity"), null, rs.getInt("unit_id"));
                return Result.success(recipeIngredient);
            }
            return Result.error(ErrorMessageFormatter.formatError(String.format("Recipe ingredient with id %d not found.", id)));
        } catch (SQLException e) {
            return Result.error(ErrorMessageFormatter.formatError(String.format("Database error: %s", e.getMessage())));
        }
    }

    @Override
    public Result<List<RecipeIngredientEntity>, String> getAll() {
        final String sql = "SELECT * FROM recipe_ingredients";

        try (Connection conn = dbContext.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            List<RecipeIngredientEntity> ingredients = new ArrayList<>();

            while (rs.next()) {
                RecipeIngredientEntity recipeIngredient = new RecipeIngredientEntity(rs.getInt("id"), null, rs.getInt("ingredient_id"), null, rs.getInt("recipe_id"),/*quantity*/0, null, rs.getInt("unit_id"));
                ingredients.add(recipeIngredient);
            }

            return Result.success(ingredients);
        } catch (SQLException e) {
            return Result.error(ErrorMessageFormatter.formatError(String.format("Database error: %s", e.getMessage())));
        }
    }

    @Override
    public Result<List<RecipeIngredientEntity>, String> getByIngredientId(int ingredientId) {
        final String sql = "SELECT * FROM recipe_ingredients WHERE ingredient_id = ?";

        try (Connection conn = dbContext.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, ingredientId);

            try (ResultSet rs = stmt.executeQuery()) {
                List<RecipeIngredientEntity> ingredients = new ArrayList<>();

                while (rs.next()) {
                    RecipeIngredientEntity recipeIngredient = new RecipeIngredientEntity(
                            rs.getInt("id"),
                            null,
                            rs.getInt("ingredient_id"),
                            null,
                            rs.getInt("recipe_id"),
                            rs.getDouble("quantity"),
                            null,
                            rs.getInt("unit_id")
                    );
                    ingredients.add(recipeIngredient);
                }

                return Result.success(ingredients);
            }
        } catch (SQLException e) {
            return Result.error(ErrorMessageFormatter.formatError(String.format("Database error: %s", e.getMessage())));
        }
    }

    @Override
    public Result<List<RecipeIngredientEntity>, String> getByRecipeId(int recipeId) {
        final String sql = "SELECT * FROM recipe_ingredients WHERE recipe_id = ?";

        try (Connection conn = dbContext.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, recipeId);

            try (ResultSet rs = stmt.executeQuery()) {
                List<RecipeIngredientEntity> ingredients = new ArrayList<>();

                while (rs.next()) {
                    RecipeIngredientEntity recipeIngredient = new RecipeIngredientEntity(
                            rs.getInt("id"),
                            null,
                            rs.getInt("ingredient_id"),
                            null,
                            rs.getInt("recipe_id"),
                            rs.getDouble("quantity"),
                            null,
                            rs.getInt("unit_id")
                    );
                    ingredients.add(recipeIngredient);
                }
                return Result.success(ingredients);
            }
        } catch (SQLException e) {
            return Result.error(ErrorMessageFormatter.formatError(String.format("Database error: %s", e.getMessage())));
        }
    }

    @Override
    public Result<List<RecipeIngredientEntity>, String> getByUnitId(int unitId) {
        final String sql = "SELECT * FROM recipe_ingredients WHERE unit_id = ?";

        try (Connection conn = dbContext.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, unitId);

            try (ResultSet rs = stmt.executeQuery()) {
                List<RecipeIngredientEntity> ingredients = new ArrayList<>();

                while (rs.next()) {
                    RecipeIngredientEntity recipeIngredient = new RecipeIngredientEntity(
                            rs.getInt("id"),
                            null,
                            rs.getInt("ingredient_id"),
                            null,
                            rs.getInt("recipe_id"),
                            rs.getDouble("quantity"),
                            null,
                            rs.getInt("unit_id")
                    );
                    ingredients.add(recipeIngredient);
                }

                if (ingredients.isEmpty()) {
                    return Result.error(ErrorMessageFormatter.formatError("No ingredients found for the specified unit ID."));
                }

                return Result.success(ingredients);
            }
        } catch (SQLException e) {
            return Result.error(ErrorMessageFormatter.formatError(String.format("Database error: %s", e.getMessage())));
        }
    }

    @Override
    public Result<Void, String> deleteByRecipeId(int recipeId) {
        final String sql = "DELETE FROM recipe_ingredients WHERE recipe_id = ?";

        try (Connection conn = dbContext.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, recipeId);

            if (!WasOperationSuccessful(stmt.executeUpdate())) {
                return Result.error(ErrorMessageFormatter.formatError("No recipe ingredient found with the given ID."));
            }

            return Result.success(null);
        } catch (SQLException e) {
            return Result.error(ErrorMessageFormatter.formatError(String.format("Database error: %s", e.getMessage())));
        }
    }
}
