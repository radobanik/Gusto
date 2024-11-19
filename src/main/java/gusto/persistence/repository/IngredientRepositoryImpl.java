package gusto.persistence.repository;

import com.github.sviperll.result4j.Result;
import gusto.common.utils.error_message_formatter.ErrorMessageFormatter;
import gusto.persistence.database.interfaces.DbContext;
import gusto.persistence.entities.IngredientEntity;
import gusto.persistence.repository.interfaces.IngredientRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

@Repository
public class IngredientRepositoryImpl extends BaseRepository implements IngredientRepository {
    private final DbContext dbContext;

    @Autowired
    public IngredientRepositoryImpl(DbContext dbContext) {
        this.dbContext = dbContext;
    }

    @Override
    public Result<IngredientEntity, String> add(IngredientEntity ingredient) {
        final String insertSql = "INSERT INTO ingredients (name, kcal) VALUES (?, ?)";
        try (Connection conn = dbContext.getConnection();
             PreparedStatement stmt = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, ingredient.name());
            stmt.setInt(2, ingredient.kcal());

            if (!WasOperationSuccessful(stmt.executeUpdate())) {
                return Result.error(ErrorMessageFormatter.formatError("No rows were inserted."));
            }

            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    int generatedId = generatedKeys.getInt(1);
                    return Result.success(new IngredientEntity(generatedId, ingredient.name(), ingredient.kcal()));
                } else {
                    return Result.error(ErrorMessageFormatter.formatError("Insert succeeded, but no ID was obtained."));
                }
            }
        } catch (SQLException e) {
            return Result.error(ErrorMessageFormatter.formatError("Database error: " + e.getMessage()));
        }
    }

    @Override
    public Result<IngredientEntity, String> update(IngredientEntity ingredient) {
        final String updateSql = "UPDATE ingredients SET name = ?, kcal = ? WHERE id = ?";
        try (Connection conn = dbContext.getConnection();
             PreparedStatement stmt = conn.prepareStatement(updateSql)) {

            stmt.setString(1, ingredient.name());
            stmt.setInt(2, ingredient.kcal());
            stmt.setInt(3, ingredient.id());

            if (!WasOperationSuccessful(stmt.executeUpdate())) {
                return Result.error(ErrorMessageFormatter.formatError("Update failed, no ingredient found with the given ID."));
            }

            return Result.success(new IngredientEntity(ingredient.id(), ingredient.name(), ingredient.kcal()));
        } catch (SQLException e) {
            return Result.error(ErrorMessageFormatter.formatError("Database error: " + e.getMessage()));
        }
    }

    @Override
    public Result<Void, String> delete(int id) {
        final String deleteSql = "DELETE FROM ingredients WHERE id = ?";
        try (Connection conn = dbContext.getConnection();
             PreparedStatement stmt = conn.prepareStatement(deleteSql)) {

            stmt.setInt(1, id);

            if (!WasOperationSuccessful(stmt.executeUpdate())) {
                return Result.error(ErrorMessageFormatter.formatError("No ingredient found with the given ID."));
            }

            return Result.success(null);
        } catch (SQLException e) {
            return Result.error(ErrorMessageFormatter.formatError("Database error: " + e.getMessage()));
        }
    }

    @Override
    public Result<IngredientEntity, String> getById(int id) {
        final String selectSql = "SELECT * FROM ingredients WHERE id = ?";
        try (Connection conn = dbContext.getConnection();
             PreparedStatement stmt = conn.prepareStatement(selectSql)) {

            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (!WasOperationSuccessful(rs.next())) {
                return Result.error(ErrorMessageFormatter.formatError(String.format("Ingredient with id %d not found.", id)));
            }

            return Result.success(new IngredientEntity(
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getInt("kcal")
            ));
        } catch (SQLException e) {
            return Result.error(ErrorMessageFormatter.formatError("Database error: " + e.getMessage()));
        }
    }

    @Override
    public Result<IngredientEntity, String> getByName(String name) {
        final String selectSql = "SELECT * FROM ingredients WHERE name = ?";
        try (Connection conn = dbContext.getConnection();
             PreparedStatement stmt = conn.prepareStatement(selectSql)) {

            stmt.setString(1, name);
            ResultSet rs = stmt.executeQuery();

            if (!WasOperationSuccessful(rs.next())) {
                return Result.error(ErrorMessageFormatter.formatError(
                        String.format("Ingredient with name '%s' not found.", name)));
            }

            return Result.success(new IngredientEntity(
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getInt("kcal")
            ));
        } catch (SQLException e) {
            return Result.error(ErrorMessageFormatter.formatError("Database error: " + e.getMessage()));
        }
    }


    @Override
    public Result<List<IngredientEntity>, String> getAll() {
        final String query = "SELECT * FROM ingredients";
        try (Connection conn = dbContext.getConnection();
             Statement stmt = conn.createStatement()) {

            ResultSet rs = stmt.executeQuery(query);
            List<IngredientEntity> ingredients = new ArrayList<>();

            while (rs.next()) {
                ingredients.add(new IngredientEntity(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getInt("kcal")
                ));
            }

            return Result.success(ingredients);
        } catch (SQLException e) {
            return Result.error(ErrorMessageFormatter.formatError("Database error: " + e.getMessage()));
        }
    }
}
