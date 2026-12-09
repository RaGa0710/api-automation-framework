package com.example.api.utils;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.Properties;

/**
 * Loads src/test/resources/config/&lt;env&gt;.properties.
 * The environment is chosen with -Denv=sit|uat|preprod (default: sit).
 * Any key can be overridden on the command line, e.g. -Dbase.uri=https://...
 */
public final class ConfigReader {

    private static final String ENV = System.getProperty("env", "sit").trim().toLowerCase();
    private static final Properties PROPERTIES = load();

    private ConfigReader() {
    }

    private static Properties load() {
        String path = "config/" + ENV + ".properties";
        try (InputStream in = ConfigReader.class.getClassLoader().getResourceAsStream(path)) {
            if (in == null) {
                throw new IllegalStateException(
                        "No config file for environment '" + ENV + "'. Expected src/test/resources/" + path);
            }
            Properties properties = new Properties();
            properties.load(in);
            return properties;
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read " + path, e);
        }
    }

    public static String environment() {
        return ENV;
    }

    /** Returns a required value, failing early with a clear message if it is missing. */
    public static String get(String key) {
        String value = System.getProperty(key, PROPERTIES.getProperty(key));
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Missing config value '" + key + "' for environment '" + ENV + "'");
        }
        return value.trim();
    }

    public static String get(String key, String defaultValue) {
        String value = System.getProperty(key, PROPERTIES.getProperty(key));
        return (value == null || value.isBlank()) ? defaultValue : value.trim();
    }

    public static boolean getBoolean(String key) {
        return Boolean.parseBoolean(get(key, "false"));
    }

    public static long getLong(String key, long defaultValue) {
        return Long.parseLong(get(key, String.valueOf(defaultValue)));
    }

    /** Secrets come from environment variables (Jenkins credentials), never from files in Git. */
    public static String secret(String environmentVariable) {
        String value = System.getenv(environmentVariable);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Environment variable " + environmentVariable + " is not set");
        }
        return value;
    }
}
