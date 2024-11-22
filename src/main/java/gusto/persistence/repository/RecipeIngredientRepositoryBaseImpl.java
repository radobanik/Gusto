package gusto.persistence.repository;

import com.github.sviperll.result4j.Result;
import gusto.common.utils.Error;
import gusto.common.utils.logger.interfaces.Logger;
import gusto.persistence.database.interfaces.DbContext;
import gusto.persistence.entities.RecipeIngredientEntity;
import gusto.persistence.repository.interfaces.RecipeIngredientRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

@Repository
public class RecipeIngredientRepositoryBaseImpl extends RepositoryBase implements RecipeIngredientRepository {

    @Autowired
    public RecipeIngredientRepositoryBaseImpl(DbContext dbContext, Logger logger) {
        super(dbContext, logger);
    }

    @Override
    public Result<RecipeIngredientEntity, Error> add(RecipeIngredientEntity entity) {
        final String sql = "INSERT INTO recipe_ingredients (ingredient_id, recipe_id, quantity, unit_id) VALUES (?, ?, ?, ?)";

        try (Connection conn = dbContext.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, entity.ingredientId());
            stmt.setInt(2, entity.recipeId());
            stmt.setDouble(3, entity.quantity());
            stmt.setInt(4, entity.unitId());

            if (!WasOperationSuccessful(stmt.executeUpdate())) {
                return logAndReturnError(new Error(new Exception("No rows were inserted.")));
            }

            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    int generatedId = generatedKeys.getInt(1);
                    return Result.success(new RecipeIngredientEntity(generatedId, entity.ingredient(), entity.ingredientId(), entity.recipe(), entity.recipeId(), entity.quantity(), entity.unit(), entity.unitId()));
                } else {
                    return logAndReturnError(new Error(new Exception("Insert succeeded, but no ID was obtained.")));
                }
            }
        } catch (SQLException e) {
            return logAndReturnError(new Error(e));
        }
    }

    @Override
    public Result<RecipeIngredientEntity, Error> update(RecipeIngredientEntity entity) {
        final String sql = "UPDATE recipe_ingredients SET ingredient_id = ?, recipe_id = ?, quantity = ?, unit_id = ? WHERE id = ?";

        try (Connection conn = dbContext.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, entity.ingredientId());
            stmt.setInt(2, entity.recipeId());
            stmt.setDouble(3, entity.quantity());
            stmt.setInt(4, entity.unitId());
            stmt.setInt(5, entity.id());

            if (!WasOperationSuccessful(stmt.executeUpdate())) {
                return logAndReturnError(new Error(new Exception("Update failed, no recipe ingredient found with the given ID.")));
            }

            return Result.success(entity);
        } catch (SQLException e) {
            return logAndReturnError(new Error(e));
        }
    }

    @Override
    public Result<Void, Error> delete(int id) {
        final String sql = "DELETE FROM recipe_ingredients WHERE id = ?";

        try (Connection conn = dbContext.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);

            if (!WasOperationSuccessful(stmt.executeUpdate())) {
                return logAndReturnError(new Error(new Exception("No recipe ingredient found with the given ID.")));
            }

            return Result.success(null);
        } catch (SQLException e) {
            return logAndReturnError(new Error(e));
        }
    }

    @Override
    public Result<RecipeIngredientEntity, Error> getById(int id) {
        final String sql = "SELECT * FROM recipe_ingredients WHERE id = ?";

        try (Connection conn = dbContext.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (!rs.next()) {
                return logAndReturnError(new Error(new Exception(String.format("Recipe ingredient with id %d not found.", id))));
            }
            RecipeIngredientEntity recipeIngredient = new RecipeIngredientEntity(id, null, rs.getInt("ingredient_id"), null, rs.getInt("recipe_id"), rs.getDouble("quantity"), null, rs.getInt("unit_id"));
            return Result.success(recipeIngredient);
        } catch (SQLException e) {
            return logAndReturnError(new Error(e));
        }
    }

    @Override
    public Result<List<RecipeIngredientEntity>, Error> getAll() {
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
            return logAndReturnError(new Error(e));
        }
    }

    @Override
    public Result<List<RecipeIngredientEntity>, Error> getByIngredientId(int ingredientId) {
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
            return logAndReturnError(new Error(e));
        }
    }

    @Override
    public Result<List<RecipeIngredientEntity>, Error> getByRecipeId(int recipeId) {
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
            return logAndReturnError(new Error(e));
        }
    }

    @Override
    public Result<List<RecipeIngredientEntity>, Error> getByUnitId(int unitId) {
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

                return Result.success(ingredients);
            }
        } catch (SQLException e) {
            return logAndReturnError(new Error(e));
        }
    }

    @Override
    public Result<Void, Error> deleteByRecipeId(int recipeId) {
        final String sql = "DELETE FROM recipe_ingredients WHERE recipe_id = ?";

        try {
            Connection conn = dbContext.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, recipeId);
            stmt.executeUpdate();

        } catch (SQLException e) {
            return logAndReturnError(new Error(e));
        }

        return Result.success(null);
    }
}
