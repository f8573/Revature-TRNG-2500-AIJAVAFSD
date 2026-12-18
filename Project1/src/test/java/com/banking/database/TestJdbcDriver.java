package com.banking.database;

import static org.mockito.Mockito.mock;

import java.sql.Connection;
import java.sql.Driver;
import java.sql.DriverManager;
import java.sql.DriverPropertyInfo;
import java.sql.SQLException;
import java.util.Properties;
import java.util.logging.Logger;

public final class TestJdbcDriver implements Driver {
    private static final TestJdbcDriver INSTANCE = new TestJdbcDriver();
    static volatile String lastUrl;
    static volatile String lastUser;
    static volatile String lastPassword;
    public static volatile Connection connection = mock(Connection.class);

    public static void register() throws SQLException {
        DriverManager.registerDriver(INSTANCE);
    }

    public static void deregister() throws SQLException {
        DriverManager.deregisterDriver(INSTANCE);
    }

    @Override
    public Connection connect(String url, Properties properties) {
        if (!acceptsURL(url)) {
            return null;
        }
        lastUrl = url;
        lastUser = properties.getProperty("user");
        lastPassword = properties.getProperty("password");
        return connection;
    }

    @Override
    public boolean acceptsURL(String url) {
        return url != null && url.startsWith("jdbc:");
    }

    @Override
    public DriverPropertyInfo[] getPropertyInfo(String url, Properties properties) {
        return new DriverPropertyInfo[0];
    }

    @Override
    public int getMajorVersion() {
        return 1;
    }

    @Override
    public int getMinorVersion() {
        return 0;
    }

    @Override
    public boolean jdbcCompliant() {
        return false;
    }

    @Override
    public Logger getParentLogger() {
        return Logger.getLogger(TestJdbcDriver.class.getName());
    }
}
