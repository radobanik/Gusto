package gusto.persistence.repository;

import com.github.sviperll.result4j.Result;
import gusto.common.utils.Error;
import gusto.common.utils.logger.interfaces.Logger;
import gusto.persistence.database.interfaces.DbContext;
import gusto.persistence.entities.IngredientEntity;
import gusto.persistence.repository.interfaces.IngredientRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

@Repository
public class IngredientRepositoryBaseImpl extends RepositoryBase implements IngredientRepository {

    @Autowired
    public IngredientRepositoryBaseImpl(DbContext dbContext, Logger logger) {
        super(dbContext, logger);
    }

    @Override
    public Result<IngredientEntity, Error> add(IngredientEntity ingredient) {
        final String insertSql = "INSERT INTO ingredients (name, kcal) VALUES (?, ?)";
        try (Connection conn = dbContext.getConnection();
             PreparedStatement stmt = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, ingredient.name());
            stmt.setInt(2, ingredient.kcal());

            if (!WasOperationSuccessful(stmt.executeUpdate())) {
                return logAndReturnError(new Error(new Exception("No rows were inserted.")));
            }

            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    int generatedId = generatedKeys.getInt(1);
                    return Result.success(new IngredientEntity(generatedId, ingredient.name(), ingredient.kcal()));
                } else {
                    return logAndReturnError(new Error(new Exception("Insert succeeded, but no ID was obtained.")));
                }
            }
        } catch (SQLException e) {
            return logAndReturnError(new Error(e));
        }
    }

    @Override
    public Result<IngredientEntity, Error> update(IngredientEntity ingredient) {
        final String updateSql = "UPDATE ingredients SET name = ?, kcal = ? WHERE id = ?";
        try (Connection conn = dbContext.getConnection();
             PreparedStatement stmt = conn.prepareStatement(updateSql)) {

            stmt.setString(1, ingredient.name());
            stmt.setInt(2, ingredient.kcal());
            stmt.setInt(3, ingredient.id());

            if (!WasOperationSuccessful(stmt.executeUpdate())) {
                return logAndReturnError(new Error(new Exception("Update failed, no ingredient found with the given ID.")));
            }

            return Result.success(new IngredientEntity(ingredient.id(), ingredient.name(), ingredient.kcal()));
        } catch (SQLException e) {
            return logAndReturnError(new Error(e));
        }
    }

    @Override
    public Result<Void, Error> delete(int id) {
        final String deleteSql = "DELETE FROM ingredients WHERE id = ?";
        try (Connection conn = dbContext.getConnection();
             PreparedStatement stmt = conn.prepareStatement(deleteSql)) {

            stmt.setInt(1, id);

            if (!WasOperationSuccessful(stmt.executeUpdate())) {
                return logAndReturnError(new Error(new Exception("No ingredient found with the given ID.")));
            }

            return Result.success(null);
        } catch (SQLException e) {
            return logAndReturnError(new Error(e));
        }
    }

    @Override
    public Result<IngredientEntity, Error> getById(int id) {
        final String selectSql = "SELECT * FROM ingredients WHERE id = ?";
        try (Connection conn = dbContext.getConnection();
             PreparedStatement stmt = conn.prepareStatement(selectSql)) {

            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (!WasOperationSuccessful(rs.next())) {
                return logAndReturnError(new Error(new Exception(String.format("Ingredient with id %d not found.", id))));
            }

            return Result.success(new IngredientEntity(
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getInt("kcal")
            ));
        } catch (SQLException e) {
            return logAndReturnError(new Error(e));
        }
    }

    @Override
    public Result<IngredientEntity, Error> getByName(String name) {
        final String selectSql = "SELECT * FROM ingredients WHERE name = ?";
        try (Connection conn = dbContext.getConnection();
             PreparedStatement stmt = conn.prepareStatement(selectSql)) {

            stmt.setString(1, name);
            ResultSet rs = stmt.executeQuery();

            if (!WasOperationSuccessful(rs.next())) {
                return new Result.Error<>(new Error(new Exception(String.format("Ingredient with name '%s' not found.", name))));
            }

            return Result.success(new IngredientEntity(
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getInt("kcal")
            ));
        } catch (SQLException e) {
            return logAndReturnError(new Error(e));
        }
    }


    @Override
    public Result<List<IngredientEntity>, Error> getAll() {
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
            return logAndReturnError(new Error(e));
        }
    }
}
