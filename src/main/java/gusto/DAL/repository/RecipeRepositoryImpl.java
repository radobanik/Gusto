package gusto.DAL.repository;

import gusto.DAL.database.H2DbContext;
import gusto.DAL.entity.CategoryEntity;
import gusto.DAL.entity.IngredientEntity;
import gusto.DAL.entity.RecipeEntity;
import gusto.DAL.repository.interfaces.RecipeRepository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RecipeRepositoryImpl implements RecipeRepository {

    public RecipeRepositoryImpl() {
    }

    @Override
    public void add(RecipeEntity entity) {
        String insertRecipeSql = "INSERT INTO recipes (name, category_id, instructions) VALUES (?, ?, ?)";
        String insertIngredientSql = "INSERT INTO recipe_ingredients (recipe_id, ingredient_id) VALUES (?, ?)";

        try (Connection conn = H2DbContext.getConnection();
             PreparedStatement recipeStmt = conn.prepareStatement(insertRecipeSql, Statement.RETURN_GENERATED_KEYS);
             PreparedStatement ingredientStmt = conn.prepareStatement(insertIngredientSql)) {

            // Insert recipe details
            recipeStmt.setString(1, entity.getName());
            recipeStmt.setInt(2, entity.getCategory().getId());
            recipeStmt.setString(3, entity.getInstructions());
            recipeStmt.executeUpdate();

            // Retrieve the generated recipe ID
            ResultSet generatedKeys = recipeStmt.getGeneratedKeys();
            if (generatedKeys.next()) {
                int recipeId = generatedKeys.getInt(1);

                // Insert ingredients related to the recipe
                for (IngredientEntity ingredient : entity.getIngredients()) {
                    ingredientStmt.setInt(1, recipeId);
                    ingredientStmt.setInt(2, ingredient.getId());
                    ingredientStmt.executeUpdate();
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void update(RecipeEntity entity) {
        String updateRecipeSql = "UPDATE recipes SET name = ?, category_id = ?, instructions = ? WHERE id = ?";
        String deleteIngredientsSql = "DELETE FROM recipe_ingredients WHERE recipe_id = ?";
        String insertIngredientSql = "INSERT INTO recipe_ingredients (recipe_id, ingredient_id) VALUES (?, ?)";

        try (Connection conn = H2DbContext.getConnection();
             PreparedStatement updateStmt = conn.prepareStatement(updateRecipeSql);
             PreparedStatement deleteStmt = conn.prepareStatement(deleteIngredientsSql);
             PreparedStatement insertIngredientStmt = conn.prepareStatement(insertIngredientSql)) {

            // Update recipe details
            updateStmt.setString(1, entity.getName());
            updateStmt.setInt(2, entity.getCategory().getId());
            updateStmt.setString(3, entity.getInstructions());
            updateStmt.setInt(4, entity.getId());
            updateStmt.executeUpdate();

            // Delete existing ingredients
            deleteStmt.setInt(1, entity.getId());
            deleteStmt.executeUpdate();

            // Insert updated ingredients
            for (IngredientEntity ingredient : entity.getIngredients()) {
                insertIngredientStmt.setInt(1, entity.getId());
                insertIngredientStmt.setInt(2, ingredient.getId());
                insertIngredientStmt.executeUpdate();
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void delete(int id) {
        String deleteRecipeSql = "DELETE FROM recipes WHERE id = ?";
        String deleteIngredientsSql = "DELETE FROM recipe_ingredients WHERE recipe_id = ?";

        try (Connection conn = H2DbContext.getConnection();
             PreparedStatement deleteRecipeStmt = conn.prepareStatement(deleteRecipeSql);
             PreparedStatement deleteIngredientsStmt = conn.prepareStatement(deleteIngredientsSql)) {

            // Delete ingredients associated with the recipe
            deleteIngredientsStmt.setInt(1, id);
            deleteIngredientsStmt.executeUpdate();

            // Delete the recipe itself
            deleteRecipeStmt.setInt(1, id);
            deleteRecipeStmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public RecipeEntity getById(int id) {
        String queryRecipe = "SELECT * FROM recipes WHERE id = ?";
        String queryIngredients = "SELECT * FROM recipe_ingredients JOIN ingredients ON recipe_ingredients.ingredient_id = ingredients.id WHERE recipe_ingredients.recipe_id = ?";
        RecipeEntity recipe = null;

        try (Connection conn = H2DbContext.getConnection();
             PreparedStatement recipeStmt = conn.prepareStatement(queryRecipe);
             PreparedStatement ingredientsStmt = conn.prepareStatement(queryIngredients)) {

            recipeStmt.setInt(1, id);
            ResultSet recipeRs = recipeStmt.executeQuery();

            if (recipeRs.next()) {
                // Get the category and recipe details
                CategoryEntity category = new CategoryRepositoryImpl().getById(recipeRs.getInt("category_id"));
                List<IngredientEntity> ingredients = new ArrayList<>();

                ingredientsStmt.setInt(1, id);
                ResultSet ingredientsRs = ingredientsStmt.executeQuery();
                while (ingredientsRs.next()) {
                    ingredients.add(new IngredientEntity(
                            ingredientsRs.getInt("id"),
                            ingredientsRs.getString("name"),
                            ingredientsRs.getDouble("quantity"),
                            new UnitRepositoryImpl().getById(ingredientsRs.getInt("unit_id"))
                    ));
                }

                recipe = new RecipeEntity(
                        id,
                        recipeRs.getString("name"),
                        ingredients,
                        category,
                        recipeRs.getString("instructions")
                );
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return recipe;
    }

    @Override
    public List<RecipeEntity> getAll() {
        String query = "SELECT * FROM recipes";
        List<RecipeEntity> recipes = new ArrayList<>();

        try (Connection conn = H2DbContext.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                recipes.add(getById(rs.getInt("id")));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return recipes;
    }

    @Override
    public List<RecipeEntity> getByName(String name) {
        String query = "SELECT * FROM recipes WHERE name LIKE ?";
        List<RecipeEntity> recipes = new ArrayList<>();

        try (Connection conn = H2DbContext.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, "%" + name + "%");
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                recipes.add(getById(rs.getInt("id")));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return recipes;
    }

    @Override
    public List<RecipeEntity> getByCategory(CategoryEntity category) {
        String query = "SELECT * FROM recipes WHERE category_id = ?";
        List<RecipeEntity> recipes = new ArrayList<>();

        try (Connection conn = H2DbContext.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, category.getId());
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                recipes.add(getById(rs.getInt("id")));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return recipes;
    }

    @Override
    public List<RecipeEntity> getByIngredient(IngredientEntity ingredient) {
        String query = "SELECT * FROM recipes JOIN recipe_ingredients ON recipes.id = recipe_ingredients.recipe_id WHERE recipe_ingredients.ingredient_id = ?";
        List<RecipeEntity> recipes = new ArrayList<>();

        try (Connection conn = H2DbContext.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, ingredient.getId());
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                recipes.add(getById(rs.getInt("id")));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return recipes;
    }
}
