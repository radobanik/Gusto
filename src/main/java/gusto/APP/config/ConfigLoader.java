package gusto.APP.config;

import java.io.InputStream;
import java.util.Properties;

public class ConfigLoader {
    private static final Properties properties = new Properties();

    private static final String CONFIGURATION_PATH = "configuration/config.properties";
    private static final String PIPELINES_CONFIGURATION_PATH = "configuration/pipelines_config.properties";

    static {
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

    private static void loadProperties(String configPath) {
        try (InputStream input = ConfigLoader.class.getClassLoader().getResourceAsStream(configPath)) {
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

    public static DatabaseConfig getDatabaseConfig() {
        String jdbcUrl = properties.getProperty("jdbc.url");
        String user = properties.getProperty("jdbc.user");
        String password = properties.getProperty("jdbc.password");

        return new DatabaseConfig(jdbcUrl, user, password);
    }
}
