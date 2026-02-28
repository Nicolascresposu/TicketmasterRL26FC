package edu.upb.tickmaster.db;

public final class DatabaseConfig {
    private final String host;
    private final String port;
    private final String name;
    private final String user;
    private final String password;
    private final String sslMode;

    private DatabaseConfig(String host, String port, String name, String user, String password, String sslMode) {
        this.host = host;
        this.port = port;
        this.name = name;
        this.user = user;
        this.password = password;
        this.sslMode = sslMode;
    }

    public static DatabaseConfig fromEnv() {
        return new DatabaseConfig(
                env("DB_HOST", "localhost"),
                env("DB_PORT", "5432"),
                env("DB_NAME", "tickmaster"),
                env("DB_USER", "postgres"),
                env("DB_PASSWORD", "password"),
                env("DB_SSLMODE", "disable")
        );
    }

    private static String env(String key, String fallback) {
        String value = System.getenv(key);
        if (value == null || value.isBlank()) {
            return fallback;
        }
        return value;
    }

    public String jdbcUrl() {
        return "jdbc:postgresql://" + host + ":" + port + "/" + name + "?sslmode=" + sslMode;
    }

    public String user() {
        return user;
    }

    public String password() {
        return password;
    }

    public String sanitizedSummary() {
        return user + "@" + host + ":" + port + "/" + name + " (sslmode=" + sslMode + ")";
    }
}
