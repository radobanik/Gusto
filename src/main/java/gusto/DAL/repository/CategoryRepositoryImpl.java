package gusto.DAL.repository;

import gusto.DAL.database.interfaces.DbContext;
import gusto.DAL.entity.CategoryEntity;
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
    public void add(CategoryEntity entity) {
        String insertSql = "INSERT INTO categories (name, color) VALUES (?, ?)";
        try (Connection conn = dbContext.getConnection();
             PreparedStatement stmt = conn.prepareStatement(insertSql)) {
            stmt.setString(1, entity.getName());
            stmt.setString(2, entity.getColor());
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void update(CategoryEntity entity) {
        String updateSql = "UPDATE categories SET name = ?, color = ? WHERE id = ?";
        try (Connection conn = dbContext.getConnection();
             PreparedStatement stmt = conn.prepareStatement(updateSql)) {
            stmt.setString(1, entity.getName());
            stmt.setString(2, entity.getColor());
            stmt.setInt(3, entity.getId());
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void delete(int id) {
        String deleteSql = "DELETE FROM categories WHERE id = ?";
        try (Connection conn = dbContext.getConnection();
             PreparedStatement stmt = conn.prepareStatement(deleteSql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public CategoryEntity getById(int id) {
        String selectSql = "SELECT * FROM categories WHERE id = ?";
        CategoryEntity category = null;

        try (Connection conn = dbContext.getConnection();
             PreparedStatement stmt = conn.prepareStatement(selectSql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                category = new CategoryEntity(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("color")
                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return category;
    }

    @Override
    public List<CategoryEntity> getAll() {
        String query = "SELECT * FROM categories";
        List<CategoryEntity> categories = new ArrayList<>();

        try (Connection conn = dbContext.getConnection();
             Statement stmt = conn.createStatement()) {
            ResultSet rs = stmt.executeQuery(query);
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
}
