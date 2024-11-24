package gusto.persistence.database.factories;

import gusto.app.config.ConfigLoader;
import gusto.persistence.database.H2DbContext;
import gusto.persistence.database.factories.interfaces.DbContextFactory;
import gusto.persistence.database.interfaces.DbContext;
import gusto.persistence.seeder.DatabaseSeeder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class DbContextFactoryImpl implements DbContextFactory<DbContext> {
    private final DatabaseSeeder databaseSeeder;
    private ConfigLoader configLoader;

    @Autowired
    public DbContextFactoryImpl(ConfigLoader configLoader, DatabaseSeeder databaseSeeder) {
        this.configLoader = configLoader;
        this.databaseSeeder = databaseSeeder;
        SeedDatabase();
    }

    public DbContext CreateDbContext() {
        return new H2DbContext(configLoader);
    }

    @Autowired
    public void setConfigLoader(ConfigLoader configLoader) {
        this.configLoader = configLoader;
    }

    private void SeedDatabase() {
        if (configLoader.getDatabaseConfig().shouldSeedInitialData()) {
            var dbContext = CreateDbContext();

            dbContext.initializeDatabase();

            databaseSeeder.SeedDatabase();
        }
    }
}

