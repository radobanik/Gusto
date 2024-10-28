package gusto.APP.config;

public record DatabaseConfig(String jdbcUrl,
                             String user,
                             String password) {}
