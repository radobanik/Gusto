package gusto.app.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class DatabaseConfig {
    private final String jdbcUrl;
    private final String user;
    private final String password;

    public DatabaseConfig(@Value("${db.jdbcUrl}") String jdbcUrl,
                          @Value("${db.user}") String user,
                          @Value("${db.password}") String password) {
        this.jdbcUrl = jdbcUrl;
        this.user = user;
        this.password = password;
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
}