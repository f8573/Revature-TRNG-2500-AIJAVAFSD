package com.banking.database;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import java.util.Map;

/** Creates direct JDBC connections using a local properties file or environment variables. */
public final class DBConnection {
    private static final String DEFAULT_URL =
            "jdbc:mysql://127.0.0.1:3307/banking_db?serverTimezone=UTC&useSSL=false&allowPublicKeyRetrieval=true";

    private DBConnection() {
    }

    public static Connection getConnection() throws SQLException {
        File configFile = new File(System.getProperty("banking.config", "config/db.properties"));
        return getConnection(configFile, System.getenv());
    }

    static Connection getConnection(File configFile, Map<String, String> environment) throws SQLException {
        Properties properties = readProperties(configFile, FileInputStream::new);

        String url = setting(environment.get("BANKING_DB_URL"), "db.url", DEFAULT_URL, properties);
        String user = setting(environment.get("BANKING_DB_USER"), "db.user", null, properties);
        String password = setting(environment.get("BANKING_DB_PASSWORD"), "db.password", null, properties);
        if (user == null) {
            throw new SQLException("Set BANKING_DB_USER or db.user in config/db.properties.");
        }

        loadDriver("com.mysql.cj.jdbc.Driver");
        return DriverManager.getConnection(url, user, password);
    }

    static Properties readProperties(File configFile, InputStreamOpener inputStreamOpener) throws SQLException {
        Properties properties = new Properties();
        if (configFile.isFile()) {
            try (InputStream input = inputStreamOpener.open(configFile)) {
                properties.load(input);
            } catch (IOException ex) {
                throw new SQLException("Could not read " + configFile.getPath(), ex);
            }
        }
        return properties;
    }

    static void loadDriver(String driverClassName) throws SQLException {
        try {
            Class.forName(driverClassName);
        } catch (ClassNotFoundException ex) {
            throw new SQLException("MySQL Connector/J is missing from the classpath.", ex);
        }
    }

    static String setting(String environmentValue, String propertyName, String fallback,
                          Properties properties) {
        String value = environmentValue;
        if (value == null || value.trim().isEmpty()) {
            value = properties.getProperty(propertyName);
        }
        return value == null || value.trim().isEmpty() ? fallback : value.trim();
    }

    @FunctionalInterface
    interface InputStreamOpener {
        InputStream open(File file) throws IOException;
    }
}
