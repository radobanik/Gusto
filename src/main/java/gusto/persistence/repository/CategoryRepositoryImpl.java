package gusto.persistence.repository;

import com.github.sviperll.result4j.Result;
import gusto.common.utils.error_message_formatter.ErrorMessageFormatter;
import gusto.persistence.database.interfaces.DbContext;
import gusto.persistence.entities.CategoryEntity;
import gusto.persistence.repository.interfaces.CategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Repository
public class CategoryRepositoryImpl extends BaseRepository implements CategoryRepository {

    private final DbContext dbContext;

    @Autowired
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

            if (!WasOperationSuccessful(stmt.executeUpdate())) {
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

            if (!WasOperationSuccessful(stmt.executeUpdate())) {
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

            if (!WasOperationSuccessful(stmt.executeUpdate())) {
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

            if (!WasOperationSuccessful(rs.next())) {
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
    public Result<CategoryEntity, String> getByName(String name) {
        final String selectSql = "SELECT * FROM categories WHERE name = ?";

        try (Connection conn = dbContext.getConnection();
             PreparedStatement stmt = conn.prepareStatement(selectSql)) {
            stmt.setString(1, name);

            ResultSet rs = stmt.executeQuery();

            if (!rs.next()) {
                return Result.error(ErrorMessageFormatter.formatError(String.format("Category with name '%s' not found.", name)));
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
    public Result<Map<Integer, CategoryEntity>, String> getCategoriesByRecipeIds(List<Integer> recipeIds) {
        if (recipeIds == null || recipeIds.isEmpty()) {
            return Result.success(new HashMap<>());
        }

        final String ids = recipeIds.stream()
                .map(String::valueOf)
                .collect(Collectors.joining(", "));

        final String query = "SELECT r.id AS recipe_id, c.id AS category_id, c.name, c.color " +
                "FROM categories c " +
                "JOIN recipes r ON r.category_id = c.id " +
                "WHERE r.id IN (" + ids + ")";

        try (Connection conn = dbContext.getConnection();
             Statement stmt = conn.createStatement()) {

            ResultSet rs = stmt.executeQuery(query);
            Map<Integer, CategoryEntity> recipeCategoryMap = new HashMap<>();

            while (rs.next()) {
                int recipeId = rs.getInt("recipe_id");
                CategoryEntity category = new CategoryEntity(
                        rs.getInt("category_id"),
                        rs.getString("name"),
                        rs.getString("color")
                );
                recipeCategoryMap.put(recipeId, category);
            }

            return Result.success(recipeCategoryMap);
        } catch (SQLException e) {
            return Result.error(ErrorMessageFormatter.formatError(String.format("Database error: %s", e.getMessage())));
        }
    }

}
