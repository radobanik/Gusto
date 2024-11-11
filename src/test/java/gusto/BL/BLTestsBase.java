package gusto.BL;

import gusto.AppContext;
import gusto.COMMON.utils.error_message_formatter.ErrorMessageFormatter;
import gusto.COMMON.utils.logger.interfaces.Logger;
import gusto.DAL.database.factories.interfaces.DbContextFactory;
import gusto.DAL.database.interfaces.DbContext;

public abstract class BLTestsBase {

    private final Logger logger;
    private final DbContextFactory dbContextFactory;

    public BLTestsBase() {
        logger = AppContext.getContext().getBean(Logger.class);
        logger.init("logs/Test");
        dbContextFactory = AppContext.getContext().getBean(DbContextFactory.class);
    }

    protected void dropDatabase() {
        try {
            DbContext dbContext = (DbContext) dbContextFactory.CreateDbContext();
            dbContext.dropAllTables();
        } catch (Exception e) {
            logger.logError(ErrorMessageFormatter.formatError("Error dropping database"));
        }
    }

    protected void cleanDatabase() {
        try {
            DbContext dbContext = (DbContext) dbContextFactory.CreateDbContext();
            dbContext.cleanDatabase();
        } catch (Exception e) {
            logger.logError(ErrorMessageFormatter.formatError("Error dropping database"));
        }
    }
}
