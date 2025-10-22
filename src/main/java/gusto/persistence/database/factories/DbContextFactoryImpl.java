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
        seedDatabase();
    }

    public DbContext createDbContext() {
        return new H2DbContext(configLoader);
    }

    @Autowired
    public void setConfigLoader(ConfigLoader configLoader) {
        this.configLoader = configLoader;
    }

    private void seedDatabase() {
        if (configLoader.getDatabaseConfig().shouldSeedInitialData()) {
            var dbContext = createDbContext();

            dbContext.initializeDatabase();

            databaseSeeder.SeedDatabase();
        }
    }
}

