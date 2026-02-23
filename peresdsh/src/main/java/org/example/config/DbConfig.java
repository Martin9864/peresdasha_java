package org.example.config;

import java.io.InputStream;
import java.util.Properties;

public class DbConfig {
    private final Properties props = new Properties();

    public DbConfig() {
        try (InputStream is = getClass().getClassLoader().getResourceAsStream("db.properties")) {
            if (is == null) throw new RuntimeException("db.properties not found in resources");
            props.load(is);
        } catch (Exception e) {
            throw new RuntimeException("Failed to load db.properties", e);
        }
    }

    public String getUrl() {
        return props.getProperty("db.url");
    }
}