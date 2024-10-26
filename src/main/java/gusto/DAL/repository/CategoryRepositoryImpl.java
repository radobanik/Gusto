package gusto.DAL.repository;

import com.github.sviperll.result4j.Result;
import gusto.COMMON.utils.error_message_formatter.ErrorMessageFormatter;
import gusto.DAL.database.interfaces.DbContext;
import gusto.DAL.entities.CategoryEntity;
import gusto.DAL.repository.interfaces.CategoryRepository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CategoryRepositoryImpl implements CategoryRepository {

    private final DbContext dbContext;

    public CategoryRepositoryImpl(DbContext dbContext) {
        this.dbContext = dbContext;
    }

    @Override
    public Result<CategoryEntity, String> add(CategoryEntity entity) {
        final String insertSql = "INSERT INTO categories (name, color) VALUES (?, ?)";
        try (Connection conn = dbContext.getConnection();
             PreparedStatement stmt = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, entity.name());
            stmt.setString(2, entity.color());

            if (!WasOperationSuccessfull(stmt.executeUpdate())) {
                return Result.error(ErrorMessageFormatter.formatError("No rows were inserted."));
            }

            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    var generatedId = generatedKeys.getInt(1);
                    return Result.success(new CategoryEntity(generatedId, entity.name(), entity.color()));
                } else {
                    return Result.error(ErrorMessageFormatter.formatError("Insert succeeded, but no ID was obtained."));
                }
            }
        } catch (SQLException e) {
            return Result.error(ErrorMessageFormatter.formatError(String.format("Database error: %s", e.getMessage())));
        }
    }

    @Override
    public Result<CategoryEntity, String> update(CategoryEntity entity) {
        final String updateSql = "UPDATE categories SET name = ?, color = ? WHERE id = ?";

        try (Connection conn = dbContext.getConnection();
             PreparedStatement stmt = conn.prepareStatement(updateSql)) {

            stmt.setString(1, entity.name());
            stmt.setString(2, entity.color());
            stmt.setInt(3, entity.id());

            if (!WasOperationSuccessfull(stmt.executeUpdate())) {
                return Result.error(ErrorMessageFormatter.formatError("Update failed, no category found with the given ID."));
            }

            return Result.success(new CategoryEntity(entity.id(), entity.name(), entity.color()));
        } catch (SQLException e) {
            return Result.error(ErrorMessageFormatter.formatError(String.format("Database error: %s", e.getMessage())));
        }
    }

    @Override
    public Result<Void, String> delete(int id) {
        final String deleteSql = "DELETE FROM categories WHERE id = ?";

        try (Connection conn = dbContext.getConnection();
             PreparedStatement stmt = conn.prepareStatement(deleteSql)) {
            stmt.setInt(1, id);

            if (!WasOperationSuccessfull(stmt.executeUpdate())) {
                return Result.error(ErrorMessageFormatter.formatError("No category found with the given ID."));
            }

            return Result.success(null);
        } catch (SQLException e) {
            return Result.error(ErrorMessageFormatter.formatError(String.format("Database error: %s", e.getMessage())));
        }
    }

    @Override
    public Result<CategoryEntity, String> getById(int id) {
        final String selectSql = "SELECT * FROM categories WHERE id = ?";

        try (Connection conn = dbContext.getConnection();
             PreparedStatement stmt = conn.prepareStatement(selectSql)) {
            stmt.setInt(1, id);

            ResultSet rs = stmt.executeQuery();

            if (!WasOperationSuccessfull(rs.next())) {
                return Result.error(ErrorMessageFormatter.formatError(String.format("Category with id %d not found.", id)));
            }
            return Result.success(new CategoryEntity(
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getString("color")
            ));
        } catch (SQLException e) {
            return Result.error(ErrorMessageFormatter.formatError(String.format("Database error: %s", e.getMessage())));
        }
    }

    @Override
    public Result<List<CategoryEntity>, String> getAll() {
        final String query = "SELECT * FROM categories";

        try (Connection conn = dbContext.getConnection();
             Statement stmt = conn.createStatement()) {
            ResultSet rs = stmt.executeQuery(query);

            List<CategoryEntity> categories = new ArrayList<>();

            while (rs.next()) {
                CategoryEntity category = new CategoryEntity(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("color")
                );
                categories.add(category);
            }

            return Result.success(categories);
        } catch (SQLException e) {
            return Result.error(ErrorMessageFormatter.formatError(String.format("Database error: %s", e.getMessage())));
        }
    }


    @Override
    public List<CategoryEntity> getByColor(String color) {
        String query = "SELECT * FROM categories WHERE color = ?";
        List<CategoryEntity> categories = new ArrayList<>();

        try (Connection conn = dbContext.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, color);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                CategoryEntity category = new CategoryEntity(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("color")
                );
                categories.add(category);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return categories;
    }

    @Override
    public List<CategoryEntity> getByName(String name) {
        String query = "SELECT * FROM categories WHERE name = ?";
        List<CategoryEntity> categories = new ArrayList<>();

        try (Connection conn = dbContext.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, name);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                CategoryEntity category = new CategoryEntity(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("color")
                );
                categories.add(category);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return categories;
    }

    private Boolean WasOperationSuccessfull(int numberOfAffectedRows) {
        return numberOfAffectedRows > 0;
    }

    private Boolean WasOperationSuccessfull(Boolean operation) {
        return operation;
    }
}
