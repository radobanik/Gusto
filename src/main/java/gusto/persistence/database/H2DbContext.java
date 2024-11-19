package gusto.persistence.database;

import gusto.app.config.ConfigLoader;
import gusto.app.config.DatabaseConfig;
import gusto.persistence.database.interfaces.DbContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

@Component
public class H2DbContext implements DbContext {

    private final DatabaseConfig databaseConfig;

    @Autowired
    public H2DbContext(ConfigLoader configLoader) {
        this.databaseConfig = configLoader.getDatabaseConfig();
    }

    @Override
    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(databaseConfig.getJdbcUrl(), databaseConfig.getUser(), databaseConfig.getPassword());
    }

    @Override
    public void initializeDatabase() {
        initTables();
    }

    private void initTables() {
        initUnitTable();
        initializeCategoryTable();
        initializeIngredientTable();
        initializeRecipeTable();
        initializeRecipeIngredientsTable();
    }

    @Override
    public void dropAllTables() {
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            stmt.execute("DROP TABLE IF EXISTS recipe_ingredients");
            stmt.execute("DROP TABLE IF EXISTS recipes");
            stmt.execute("DROP TABLE IF EXISTS ingredients");
            stmt.execute("DROP TABLE IF EXISTS categories");
            stmt.execute("DROP TABLE IF EXISTS units");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void cleanDatabase() {
        dropAllTables();
        initializeDatabase();
    }

    private void initUnitTable() {
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            String createTableSql = """
                        CREATE TABLE IF NOT EXISTS units (
                            id INT PRIMARY KEY AUTO_INCREMENT,
                            name VARCHAR(255),
                            base_unit VARCHAR(255),
                            quantity_base_unit DOUBLE,
                            is_base BOOLEAN DEFAULT FALSE
                        );
                    """;
            stmt.execute(createTableSql);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void initializeCategoryTable() {
        String createTableSql = """
                    CREATE TABLE IF NOT EXISTS categories (
                        id INT PRIMARY KEY AUTO_INCREMENT,
                        name VARCHAR(255) NOT NULL,
                        color VARCHAR(255) NOT NULL
                    );
                """;

        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            stmt.execute(createTableSql);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void initializeIngredientTable() {
        String createTableSql = """
                    CREATE TABLE IF NOT EXISTS ingredients (
                        id INT AUTO_INCREMENT PRIMARY KEY,
                        name VARCHAR(255) NOT NULL,
                        kcal INT NOT NULL
                    );
                """;

        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            stmt.execute(createTableSql);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void initializeRecipeTable() {
        String createTableSql = """
                    CREATE TABLE IF NOT EXISTS recipes (
                        id INT AUTO_INCREMENT PRIMARY KEY,
                        name VARCHAR(255) NOT NULL,
                        description TEXT,
                        category_id INT NOT NULL,
                        instructions TEXT NOT NULL,
                        portions INT NOT NULL,
                        preparation_time INT NOT NULL,
                        last_change TIMESTAMP NOT NULL,
                        FOREIGN KEY (category_id) REFERENCES categories(id)
                    );
                """;

        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            stmt.execute(createTableSql);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void initializeRecipeIngredientsTable() {
        String createTableSql = """
                    CREATE TABLE IF NOT EXISTS recipe_ingredients (
                        id INT AUTO_INCREMENT PRIMARY KEY,
                        recipe_id INT NOT NULL,
                        ingredient_id INT NOT NULL,
                        quantity DOUBLE NOT NULL,
                        unit_id INT NOT NULL,
                        FOREIGN KEY (recipe_id) REFERENCES recipes(id),
                        FOREIGN KEY (ingredient_id) REFERENCES ingredients(id),
                        FOREIGN KEY (unit_id) REFERENCES units(id)
                    );
                """;

        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            stmt.execute(createTableSql);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
