package gusto.DAL.unit_of_work;

import gusto.DAL.database.interfaces.DbContext;
import gusto.DAL.repository.factories.interfaces.IRepositoryFactory;
import gusto.DAL.unit_of_work.exceptions.UnitOfWorkException;
import gusto.DAL.unit_of_work.interfaces.IUnitOfWork;

import java.sql.Connection;
import java.sql.SQLException;

public class UnitOfWork implements IUnitOfWork {

    private final DbContext dbContext;
    private final IRepositoryFactory repositoryFactory;
    private final Connection connection;
    private boolean isTransactionSuccessful;

    public UnitOfWork(DbContext dbContext, IRepositoryFactory repositoryFactory) throws UnitOfWorkException {
        this.dbContext = dbContext;
        this.repositoryFactory = repositoryFactory;
        this.connection = initializeConnection(dbContext);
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

    public <T> T getRepository(Class<T> repositoryClass) {
        return repositoryFactory.createRepository(repositoryClass, dbContext);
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
            throw new UnitOfWorkException("Error rolling back transaction: " + e.getMessage(),e);
        }
    }

    @Override
    public void close() throws UnitOfWorkException {
        try {
            handleTransaction();
            resetAutoCommit();
        } catch (SQLException e) {
            throw new UnitOfWorkException("Error closing the UnitOfWork: " + e.getMessage(),e);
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
