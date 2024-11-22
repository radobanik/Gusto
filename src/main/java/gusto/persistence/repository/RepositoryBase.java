package gusto.persistence.repository;

import com.github.sviperll.result4j.Result;
import gusto.common.utils.Error;
import gusto.common.utils.logger.interfaces.Logger;
import gusto.persistence.database.interfaces.DbContext;

public abstract class RepositoryBase {

    protected final DbContext dbContext;
    protected final Logger logger;

    RepositoryBase(DbContext dbContext, Logger logger) {
        this.dbContext = dbContext;
        this.logger = logger;
    }

    protected <T> Result<T, Error> logAndReturnError(Error error) {
        logger.logError(error.getMessage());
        return new Result.Error<>(error);
    }

    protected Boolean WasOperationSuccessful(int numberOfAffectedRows) {
        return numberOfAffectedRows > 0;
    }

    protected Boolean WasOperationSuccessful(Boolean operation) {
        return operation;
    }
}

