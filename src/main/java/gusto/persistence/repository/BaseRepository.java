package gusto.persistence.repository;

public abstract class BaseRepository {
    protected Boolean WasOperationSuccessful(int numberOfAffectedRows) {
        return numberOfAffectedRows > 0;
    }

    protected Boolean WasOperationSuccessful(Boolean operation) {
        return operation;
    }
}

