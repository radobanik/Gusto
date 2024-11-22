package gusto.persistence.unitofwork;

import gusto.persistence.database.interfaces.DbContext;
import gusto.persistence.repository.factories.interfaces.RepositoryFactory;
import gusto.persistence.repository.interfaces.Repository;
import gusto.persistence.unitofwork.exceptions.UnitOfWorkException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.sql.Connection;
import java.sql.SQLException;

@Component
public class UnitOfWorkImpl implements gusto.persistence.unitofwork.interfaces.UnitOfWork {

    private final RepositoryFactory repositoryFactory;
    private final Connection connection;
    private boolean isTransactionSuccessful;

    @Autowired
    public UnitOfWorkImpl(DbContext dbContext, RepositoryFactory repositoryFactory) throws UnitOfWorkException {
        this.repositoryFactory = repositoryFactory;
        this.connection = initializeConnection(dbContext);
        dbContext.initializeDatabase();
        this.isTransactionSuccessful = false;
    }

    private Connection initializeConnection(DbContext dbContext) throws UnitOfWorkException {
        try {
            var connection = dbContext.getConnection();
            connection.setAutoCommit(false);
            return connection;
        } catch (SQLException e) {
            throw new UnitOfWorkException("Failed to set up the database connection.", e);
        }
    }

    public <T extends Repository<?>> T getRepository(Class<T> repositoryClass) {
        return repositoryFactory.createRepository(repositoryClass);
    }

    @Override
    public void commit() throws UnitOfWorkException {
        try {
            checkTransactionStatus();
            connection.commit();
            isTransactionSuccessful = true;
        } catch (SQLException e) {
            throw new UnitOfWorkException("Error committing transaction: " + e.getMessage(), e);
        }
    }

    @Override
    public void rollback() throws UnitOfWorkException {
        try {
            checkTransactionStatus();
            connection.rollback();
        } catch (SQLException e) {
            throw new UnitOfWorkException("Error rolling back transaction: " + e.getMessage(), e);
        }
    }

    @Override
    public void close() throws UnitOfWorkException {
        try {
            handleTransaction();
            resetAutoCommit();
        } catch (SQLException e) {
            throw new UnitOfWorkException("Error closing the UnitOfWork: " + e.getMessage(), e);
        }
    }

    private void checkTransactionStatus() throws UnitOfWorkException {
        if (isTransactionSuccessful) {
            throw new UnitOfWorkException("Transaction has already been completed.");
        }
    }

    private void handleTransaction() throws UnitOfWorkException {
        if (!isTransactionSuccessful) {
            rollback();
        }
    }

    private void resetAutoCommit() throws SQLException {
        if (connection != null && !connection.isClosed()) {
            connection.setAutoCommit(true);
        }
    }
}
