package com.janathulfrathose.janathulfrathosemart.config;

/**
 * Central place for configuration values. Everything is read from
 * environment variables or system properties, with safe defaults, so
 * credentials never have to live in source code. .env is consumed by the
 * deployment scripts, not by this class.
 */
public final class AppConfig {

    private AppConfig() {
    }

    public static String get(String key, String fallback) {
        String value = System.getenv(key);
        if (value != null && !value.isBlank()) {
            return value;
        }
        String prop = System.getProperty(key);
        return (prop != null && !prop.isBlank()) ? prop : fallback;
    }

    public static String jdbcUrl() {
        return get("DATABASE_URL",
                "jdbc:h2:file:./janathulfrathosemart-data/janathulfrathosemart;AUTO_SERVER=TRUE");
    }

    public static String jdbcUser() {
        return get("DATABASE_USER", "sa");
    }

    public static String jdbcPassword() {
        return get("DATABASE_PASSWORD", "");
    }

    public static String jdbcDriver() {
        return get("DATABASE_DRIVER", "org.h2.Driver");
    }

    public static int poolMaxSize() {
        return parseInt("DB_POOL_MAX_SIZE", 10);
    }

    public static int poolMinIdle() {
        return parseInt("DB_POOL_MIN_IDLE", 2);
    }

    public static long poolConnectionTimeoutMs() {
        return parseInt("DB_POOL_CONNECTION_TIMEOUT", 30000);
    }

    public static boolean autoSeed() {
        return Boolean.parseBoolean(get("DB_AUTO_SEED", "true"));
    }

    private static int parseInt(String key, int fallback) {
        try {
            return Integer.parseInt(get(key, String.valueOf(fallback)));
        } catch (NumberFormatException e) {
            return fallback;
        }
    }
}