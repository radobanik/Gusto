package gusto.DAL.repository;

import gusto.DAL.database.H2DbContext;
import gusto.DAL.database.interfaces.DbContext;
import gusto.DAL.entity.CategoryEntity;
import gusto.DAL.entity.IngredientEntity;
import gusto.DAL.entity.RecipeEntity;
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
    public void add(RecipeEntity entity) {
        String insertRecipeSql = "INSERT INTO recipes (name, description, category_id, instructions, portions, preparation_time, last_change) VALUES (?, ?, ?, ?, ?, ?, ?)";
        String insertIngredientSql = "INSERT INTO recipe_ingredients (recipe_id, ingredient_id) VALUES (?, ?)";

        try (Connection conn =  dbContext.getConnection();
             PreparedStatement recipeStmt = conn.prepareStatement(insertRecipeSql, Statement.RETURN_GENERATED_KEYS);
             PreparedStatement ingredientStmt = conn.prepareStatement(insertIngredientSql)) {

            setRecipeParameters(recipeStmt, entity);
            recipeStmt.executeUpdate();

            int recipeId = getGeneratedId(recipeStmt);
            if (recipeId != -1) {
                addIngredients(ingredientStmt, recipeId, entity.getIngredients());
            }
        } catch (SQLException e) {
            handleSQLException(e);
        }
    }

    @Override
    public void update(RecipeEntity entity) {
        String updateRecipeSql = "UPDATE recipes SET name = ?, description = ?, category_id = ?, instructions = ?, portions = ?, preparation_time = ?, last_change = ? WHERE id = ?";
        String deleteIngredientsSql = "DELETE FROM recipe_ingredients WHERE recipe_id = ?";
        String insertIngredientSql = "INSERT INTO recipe_ingredients (recipe_id, ingredient_id) VALUES (?, ?)";

        try (Connection conn =  dbContext.getConnection();
             PreparedStatement updateStmt = conn.prepareStatement(updateRecipeSql);
             PreparedStatement deleteStmt = conn.prepareStatement(deleteIngredientsSql);
             PreparedStatement insertIngredientStmt = conn.prepareStatement(insertIngredientSql)) {

            setRecipeParameters(updateStmt, entity);
            updateStmt.setInt(8, entity.getId());
            updateStmt.executeUpdate();

            deleteIngredients(deleteStmt, entity.getId());
            addIngredients(insertIngredientStmt, entity.getId(), entity.getIngredients());
        } catch (SQLException e) {
            handleSQLException(e);
        }
    }

    @Override
    public void delete(int id) {
        String deleteRecipeSql = "DELETE FROM recipes WHERE id = ?";
        String deleteIngredientsSql = "DELETE FROM recipe_ingredients WHERE recipe_id = ?";

        try (Connection conn =  dbContext.getConnection();
             PreparedStatement deleteIngredientsStmt = conn.prepareStatement(deleteIngredientsSql);
             PreparedStatement deleteRecipeStmt = conn.prepareStatement(deleteRecipeSql)) {

            deleteIngredients(deleteIngredientsStmt, id);
            deleteRecipeStmt.setInt(1, id);
            deleteRecipeStmt.executeUpdate();
        } catch (SQLException e) {
            handleSQLException(e);
        }
    }

    @Override
    public RecipeEntity getById(int id) {
        String queryRecipe = "SELECT * FROM recipes WHERE id = ?";
        String queryIngredients = "SELECT * FROM recipe_ingredients JOIN ingredients ON recipe_ingredients.ingredient_id = ingredients.id WHERE recipe_ingredients.recipe_id = ?";
        RecipeEntity recipe = null;

        try (Connection conn =  dbContext.getConnection();
             PreparedStatement recipeStmt = conn.prepareStatement(queryRecipe);
             PreparedStatement ingredientsStmt = conn.prepareStatement(queryIngredients)) {

            recipeStmt.setInt(1, id);
            ResultSet recipeRs = recipeStmt.executeQuery();

            if (recipeRs.next()) {
                CategoryEntity category = new CategoryRepositoryImpl().getById(recipeRs.getInt("category_id"));
                List<IngredientEntity> ingredients = getIngredients(ingredientsStmt, id);

                recipe = new RecipeEntity(
                        id,
                        recipeRs.getString("name"),
                        ingredients,
                        category,
                        recipeRs.getString("instructions"),
                        recipeRs.getInt("portions"),
                        recipeRs.getInt("preparation_time")
                );
                recipe.setDescription(recipeRs.getString("description"));
                recipe.setLastChange(recipeRs.getObject("last_change", LocalDateTime.class));
            }
        } catch (SQLException e) {
            handleSQLException(e);
        }
        return recipe;
    }

    @Override
    public List<RecipeEntity> getAll() {
        String query = "SELECT * FROM recipes";
        List<RecipeEntity> recipes = new ArrayList<>();

        try (Connection conn = dbContext.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                recipes.add(getById(rs.getInt("id")));
            }
        } catch (SQLException e) {
            handleSQLException(e);
        }
        return recipes;
    }

    @Override
    public List<RecipeEntity> getByName(String name) {
        String query = "SELECT * FROM recipes WHERE name LIKE ?";
        List<RecipeEntity> recipes = new ArrayList<>();

        try (Connection conn =  dbContext.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, "%" + name + "%");
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                recipes.add(getById(rs.getInt("id")));
            }
        } catch (SQLException e) {
            handleSQLException(e);
        }
        return recipes;
    }

    @Override
    public List<RecipeEntity> getByCategory(CategoryEntity category) {
        String query = "SELECT * FROM recipes WHERE category_id = ?";
        List<RecipeEntity> recipes = new ArrayList<>();

        try (Connection conn = dbContext.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, category.getId());
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                recipes.add(getById(rs.getInt("id")));
            }
        } catch (SQLException e) {
            handleSQLException(e);
        }
        return recipes;
    }

    @Override
    public List<RecipeEntity> getByIngredient(IngredientEntity ingredient) {
        String query = "SELECT * FROM recipes JOIN recipe_ingredients ON recipes.id = recipe_ingredients.recipe_id WHERE recipe_ingredients.ingredient_id = ?";
        List<RecipeEntity> recipes = new ArrayList<>();

        try (Connection conn =  dbContext.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, ingredient.getId());
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                recipes.add(getById(rs.getInt("id")));
            }
        } catch (SQLException e) {
            handleSQLException(e);
        }
        return recipes;
    }

    private void setRecipeParameters(PreparedStatement stmt, RecipeEntity entity) throws SQLException {
        stmt.setString(1, entity.getName());
        stmt.setString(2, entity.getDescription());
        stmt.setInt(3, entity.getCategory().getId());
        stmt.setString(4, entity.getInstructions());
        stmt.setInt(5, entity.getPortions());
        stmt.setInt(6, entity.getPreparationTime());
        stmt.setObject(7, entity.getLastChange());
    }

    private int getGeneratedId(PreparedStatement stmt) throws SQLException {
        ResultSet generatedKeys = stmt.getGeneratedKeys();
        return generatedKeys.next() ? generatedKeys.getInt(1) : -1;
    }

    private void addIngredients(PreparedStatement stmt, int recipeId, List<IngredientEntity> ingredients) throws SQLException {
        for (IngredientEntity ingredient : ingredients) {
            stmt.setInt(1, recipeId);
            stmt.setInt(2, ingredient.getId());
            stmt.executeUpdate();
        }
    }

    private void deleteIngredients(PreparedStatement stmt, int recipeId) throws SQLException {
        stmt.setInt(1, recipeId);
        stmt.executeUpdate();
    }

    private List<IngredientEntity> getIngredients(PreparedStatement stmt, int recipeId) throws SQLException {
        List<IngredientEntity> ingredients = new ArrayList<>();
        stmt.setInt(1, recipeId);
        ResultSet ingredientsRs = stmt.executeQuery();
        while (ingredientsRs.next()) {
            ingredients.add(new IngredientEntity(
                    ingredientsRs.getInt("id"),
                    ingredientsRs.getString("name"),
                    ingredientsRs.getDouble("quantity"),
                    new UnitRepositoryImpl(dbContext).getById(ingredientsRs.getInt("unit_id"))
            ));
        }
        return ingredients;
    }

    private void handleSQLException(SQLException e) {
        // Handle exception logging or rethrowing as needed
        e.printStackTrace();
    }
}
