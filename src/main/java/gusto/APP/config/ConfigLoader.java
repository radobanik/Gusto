package gusto.APP.config;

import java.io.InputStream;
import java.util.Properties;

public class ConfigLoader {
    private static final Properties properties = new Properties();

    private static final String CONFIGURATION_PATH = "configuration/config.properties";

    static {
        try (InputStream input = ConfigLoader.class.getClassLoader().getResourceAsStream(CONFIGURATION_PATH)) {
            if (input == null) {
                System.out.println("Classpath: " + System.getProperty("java.class.path"));
                System.out.println("Unable to find config.properties");
                throw new RuntimeException("Unable to find config.properties");
            }
            properties.load(input);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    public static DatabaseConfig getDatabaseConfig() {
        String jdbcUrl = properties.getProperty("jdbc.url");
        String user = properties.getProperty("jdbc.user");
        String password = properties.getProperty("jdbc.password");

        return new DatabaseConfig(jdbcUrl, user, password);
    }
}
