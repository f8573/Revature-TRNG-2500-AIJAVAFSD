package com.banking.database;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class DBConnectionTest {
    @BeforeAll
    static void registerDriver() throws SQLException {
        TestJdbcDriver.register();
    }

    @AfterAll
    static void deregisterDriver() throws SQLException {
        TestJdbcDriver.deregister();
    }

    @Test
    void readsExistingPropertiesAndSkipsMissingFile(@TempDir File directory) throws Exception {
        File config = new File(directory, "db.properties");
        Files.write(config.toPath(), "db.user=demo\ndb.password=secret\n".getBytes(StandardCharsets.UTF_8));

        Properties loaded = DBConnection.readProperties(config, java.io.FileInputStream::new);
        Properties absent = DBConnection.readProperties(new File(directory, "missing.properties"),
                java.io.FileInputStream::new);

        assertEquals("demo", loaded.getProperty("db.user"));
        assertEquals("secret", loaded.getProperty("db.password"));
        assertEquals(0, absent.size());
    }

    @Test
    void wrapsConfigurationReadFailures(@TempDir File directory) throws Exception {
        File config = new File(directory, "db.properties");
        Files.write(config.toPath(), new byte[]{1});

        SQLException failure = assertThrows(SQLException.class,
                () -> DBConnection.readProperties(config, ignored -> {
                    throw new IOException("read failed");
                }));
        assertEquals("Could not read " + config.getPath(), failure.getMessage());
        assertEquals(IOException.class, failure.getCause().getClass());
    }

    @Test
    void choosesEnvironmentThenPropertiesThenFallback() {
        Properties properties = new Properties();
        properties.setProperty("setting", "  property value  ");

        assertEquals("environment", DBConnection.setting(" environment ", "setting", "fallback", properties));
        assertEquals("property value", DBConnection.setting("  ", "setting", "fallback", properties));
        assertEquals("fallback", DBConnection.setting(null, "missing", "fallback", properties));
        properties.setProperty("blank", "   ");
        assertEquals("fallback", DBConnection.setting(null, "blank", "fallback", properties));
    }

    @Test
    void loadsDriverOrReportsMissingDriver() throws Exception {
        DBConnection.loadDriver("com.mysql.cj.jdbc.Driver");

        SQLException failure = assertThrows(SQLException.class, () -> DBConnection.loadDriver("missing.Driver"));
        assertEquals("MySQL Connector/J is missing from the classpath.", failure.getMessage());
        assertEquals(ClassNotFoundException.class, failure.getCause().getClass());
    }

    @Test
    void connectsUsingPropertiesWhenEnvironmentIsEmpty(@TempDir File directory) throws Exception {
        File config = writeConfig(directory, "jdbc:coverage:properties", "file-user", "file-password");
        Connection expected = mock(Connection.class);
        TestJdbcDriver.connection = expected;

        Connection connection = DBConnection.getConnection(config, Collections.<String, String>emptyMap());

        assertSame(expected, connection);
        assertEquals("jdbc:coverage:properties", TestJdbcDriver.lastUrl);
        assertEquals("file-user", TestJdbcDriver.lastUser);
        assertEquals("file-password", TestJdbcDriver.lastPassword);
    }

    @Test
    void connectsUsingEnvironmentOverridesAndDefaultUrl(@TempDir File directory) throws Exception {
        File config = writeConfig(directory, "jdbc:coverage:file", "file-user", "file-password");
        Map<String, String> environment = new HashMap<>();
        environment.put("BANKING_DB_URL", " jdbc:coverage:environment ");
        environment.put("BANKING_DB_USER", " environment-user ");
        environment.put("BANKING_DB_PASSWORD", " environment-password ");
        Connection expected = mock(Connection.class);
        TestJdbcDriver.connection = expected;

        assertSame(expected, DBConnection.getConnection(config, environment));
        assertEquals("jdbc:coverage:environment", TestJdbcDriver.lastUrl);
        assertEquals("environment-user", TestJdbcDriver.lastUser);
        assertEquals("environment-password", TestJdbcDriver.lastPassword);

        environment.remove("BANKING_DB_URL");
        assertEquals("jdbc:mysql://default",
                DBConnection.setting(null, "missing", "jdbc:mysql://default", new Properties()));
    }

    @Test
    void rejectsMissingDatabaseUsername(@TempDir File directory) {
        File config = new File(directory, "empty.properties");
        assertThrows(SQLException.class,
                () -> DBConnection.getConnection(config, Collections.<String, String>emptyMap()));
    }

    private static File writeConfig(File directory, String url, String user, String password) throws IOException {
        File config = new File(directory, "db.properties");
        String contents = "db.url=" + url + "\ndb.user=" + user + "\ndb.password=" + password + "\n";
        Files.write(config.toPath(), contents.getBytes(StandardCharsets.UTF_8));
        return config;
    }
}
