package gusto.DAL.database.factories;

import gusto.APP.config.ConfigLoader;
import gusto.APP.config.DatabaseConfig;
import gusto.DAL.database.H2DbContext;
import gusto.DAL.database.factories.interfaces.DbContextFactory;
import gusto.DAL.database.interfaces.DbContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class DbContextFactoryImpl implements DbContextFactory<DbContext>
{
    private ConfigLoader configLoader;

    @Autowired
    public DbContextFactoryImpl(ConfigLoader configLoader) {
        this.configLoader = configLoader;
    }

    public DbContext CreateDbContext(){
        return new H2DbContext(configLoader);
    }

    @Autowired
    public void setConfigLoader(ConfigLoader configLoader) {
        this.configLoader = configLoader;
    }
}

