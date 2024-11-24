package gusto.app.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class DatabaseConfig {
    private final String jdbcUrl;
    private final String user;
    private final String password;
    private final boolean shouldSeedInitialData;

    public DatabaseConfig(@Value("${db.jdbcUrl}") String jdbcUrl,
                          @Value("${db.user}") String user,
                          @Value("${db.password}") String password,
                          @Value("${db.password}") String shouldSeedInitialData) {
        this.jdbcUrl = jdbcUrl;
        this.user = user;
        this.password = password;
        this.shouldSeedInitialData = Boolean.parseBoolean(shouldSeedInitialData);
    }

    public String getJdbcUrl() {
        return jdbcUrl;
    }

    public String getUser() {
        return user;
    }

    public String getPassword() {
        return password;
    }

    public boolean shouldSeedInitialData() {
        return shouldSeedInitialData;
    }
}