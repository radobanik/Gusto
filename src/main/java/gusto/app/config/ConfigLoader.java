package gusto.app.config;

import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.util.Properties;

@Component
public class ConfigLoader {

    private static final String CONFIGURATION_PATH = "configuration/config.properties";
    private static final String PIPELINES_CONFIGURATION_PATH = "configuration/pipelines_config.properties";
    private final Properties properties = new Properties();

    public ConfigLoader() {
        try {
            loadProperties(CONFIGURATION_PATH);
        } catch (RuntimeException e) {
            System.out.println("Failed to load properties from primary path: " + CONFIGURATION_PATH);
            System.out.println("Attempting to load from fallback path: " + PIPELINES_CONFIGURATION_PATH);
            try {
                loadProperties(PIPELINES_CONFIGURATION_PATH);
            } catch (RuntimeException ex) {
                ex.printStackTrace();
                throw new RuntimeException("Unable to find config.properties in both primary and fallback paths");
            }
        }
    }

    private void loadProperties(String configPath) {
        try (InputStream input = getClass().getClassLoader().getResourceAsStream(configPath)) {
            if (input == null) {
                System.out.println("Classpath: " + System.getProperty("java.class.path"));
                throw new RuntimeException("Unable to find config.properties at " + configPath);
            }
            properties.load(input);
        } catch (Exception ex) {
            ex.printStackTrace();
            throw new RuntimeException("Failed to load properties from " + configPath, ex);
        }
    }

    public DatabaseConfig getDatabaseConfig() {
        String jdbcUrl = properties.getProperty("jdbc.url");
        String user = properties.getProperty("jdbc.user");
        String password = properties.getProperty("jdbc.password");
        String shouldSeedInitialData = properties.getProperty("shouldSeedInitialData");

        return new DatabaseConfig(jdbcUrl, user, password, shouldSeedInitialData);
    }
}
