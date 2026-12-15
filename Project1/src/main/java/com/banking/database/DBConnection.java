package com.banking.database;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/** Creates direct JDBC connections using a local properties file or environment variables. */
public final class DBConnection {
    private static final String DEFAULT_URL =
            "jdbc:mysql://127.0.0.1:3307/banking_db?serverTimezone=UTC&useSSL=false&allowPublicKeyRetrieval=true";

    private DBConnection() {
    }

    public static Connection getConnection() throws SQLException {
        Properties properties = new Properties();
        File configFile = new File(System.getProperty("banking.config", "config/db.properties"));
        if (configFile.isFile()) {
            try (FileInputStream input = new FileInputStream(configFile)) {
                properties.load(input);
            } catch (IOException ex) {
                throw new SQLException("Could not read " + configFile.getPath(), ex);
            }
        }

        String url = setting("BANKING_DB_URL", "db.url", DEFAULT_URL, properties);
        String user = setting("BANKING_DB_USER", "db.user", null, properties);
        String password = setting("BANKING_DB_PASSWORD", "db.password", null, properties);
        if (user == null || user.trim().isEmpty()) {
            throw new SQLException("Set BANKING_DB_USER or db.user in config/db.properties.");
        }

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException ex) {
            throw new SQLException("MySQL Connector/J is missing from the classpath.", ex);
        }
        return DriverManager.getConnection(url, user, password);
    }

    private static String setting(String environmentName, String propertyName, String fallback,
                                  Properties properties) {
        String value = System.getenv(environmentName);
        if (value == null || value.trim().isEmpty()) {
            value = properties.getProperty(propertyName);
        }
        return value == null || value.trim().isEmpty() ? fallback : value.trim();
    }
}
