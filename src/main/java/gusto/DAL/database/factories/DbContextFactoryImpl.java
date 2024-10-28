package gusto.DAL.database.factories;

import gusto.APP.config.DatabaseConfig;
import gusto.DAL.database.H2DbContext;
import gusto.DAL.database.factories.interfaces.DbContextFactory;
import gusto.DAL.database.interfaces.DbContext;

public class DbContextFactoryImpl implements DbContextFactory<DbContext>
{
    private final DatabaseConfig databaseConfig;

    public DbContextFactoryImpl(DatabaseConfig databaseConfig) {
        this.databaseConfig = databaseConfig;
    }

    public DbContext CreateDbContext(){
        return new H2DbContext(databaseConfig);
    }
}

