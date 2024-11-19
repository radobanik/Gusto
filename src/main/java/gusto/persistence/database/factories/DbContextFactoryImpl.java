package gusto.persistence.database.factories;

import gusto.app.config.ConfigLoader;
import gusto.persistence.database.H2DbContext;
import gusto.persistence.database.factories.interfaces.DbContextFactory;
import gusto.persistence.database.interfaces.DbContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class DbContextFactoryImpl implements DbContextFactory<DbContext> {
    private ConfigLoader configLoader;

    @Autowired
    public DbContextFactoryImpl(ConfigLoader configLoader) {
        this.configLoader = configLoader;
    }

    public DbContext CreateDbContext() {
        return new H2DbContext(configLoader);
    }

    @Autowired
    public void setConfigLoader(ConfigLoader configLoader) {
        this.configLoader = configLoader;
    }
}

