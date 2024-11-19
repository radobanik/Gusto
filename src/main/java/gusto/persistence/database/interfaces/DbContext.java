package gusto.persistence.database.interfaces;

import java.sql.Connection;
import java.sql.SQLException;

public interface DbContext {

    /**
     * Gets a connection to the database.
     *
     * @return a Connection object to interact with the database
     * @throws SQLException if a database access error occurs
     */
    Connection getConnection() throws SQLException;

    /**
     * Initializes the database schema by creating all necessary tables.
     */
    void initializeDatabase();

    /**
     * Drops all tables in the database.
     */
    void dropAllTables();

    /**
     * Cleans the database by dropping all tables and reinitializing the schema.
     */
    void cleanDatabase();
}
