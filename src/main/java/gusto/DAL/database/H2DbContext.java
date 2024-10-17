package gusto.DAL.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class H2DbContext {

    private static final String JDBC_URL = "jdbc:h2:./data/CookBookH2Db";
    private static final String USER = "sa";
    private static final String PASSWORD = "";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(JDBC_URL, USER, PASSWORD);
    }

    public static void initializeDatabase() {
        initUnitTable();
        initializeCategoryTable();
        initializeIngredientTable();
    }

    private static void initUnitTable() {
        try (Connection conn = getConnection()) {
            Statement stmt = conn.createStatement();

            String createTableSql =
                    ("CREATE TABLE IF NOT EXISTS units " +
                            "(" +
                                "id INT PRIMARY KEY AUTO_INCREMENT, " +
                                "name VARCHAR(255), " +
                                "base_unit VARCHAR(255), " +
                                "quantity_base_unit DOUBLE" +
                            ")").formatted();

            stmt.execute(createTableSql);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private static void initializeCategoryTable() {
        String createTableSql = """
            CREATE TABLE IF NOT EXISTS categories (
                id INT PRIMARY KEY AUTO_INCREMENT,
                name VARCHAR(255) NOT NULL,
                color VARCHAR(7) NOT NULL
            );
        """;

        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            stmt.execute(createTableSql);
            System.out.println("Category table created successfully.");
        } catch (SQLException e) {
            System.err.println("Error creating category table: " + e.getMessage());
        }
    }

    private static void initializeIngredientTable() {
        String createTableSql = "CREATE TABLE IF NOT EXISTS ingredients (" +
                                "id INT AUTO_INCREMENT PRIMARY KEY, " +
                                "name VARCHAR(255) NOT NULL, " +
                                "quantity DOUBLE NOT NULL, " +
                                "unit_id INT NOT NULL, " +
                                "FOREIGN KEY (unit_id) REFERENCES units(id)" +
                                ");";

        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            stmt.execute(createTableSql);
            System.out.println("Ingredients table initialized successfully.");
        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("Failed to initialize ingredients table.");
        }
    }


}
