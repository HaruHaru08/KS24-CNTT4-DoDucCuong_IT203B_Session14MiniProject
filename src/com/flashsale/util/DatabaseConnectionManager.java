package com.flashsale.util;

import java.io.File;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLClassLoader;
import java.sql.Connection;
import java.sql.Driver;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.DriverPropertyInfo;
import java.sql.SQLFeatureNotSupportedException;
import java.util.Properties;
import java.util.logging.Logger;

public class DatabaseConnectionManager {
    private static DatabaseConnectionManager instance;

    private static final String DEFAULT_DRIVER = "com.mysql.cj.jdbc.Driver";
    private static final String DEFAULT_URL =
            "jdbc:mysql://localhost:3306/db_flashsale?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Ho_Chi_Minh";
    private static final String DEFAULT_USER = "root";
    private static final String DEFAULT_PASSWORD = "Cuong250806@";

    private final String driverClassName;
    private final String url;
    private final String user;
    private final String password;
    private final boolean driverLoaded;

    private DatabaseConnectionManager() {
        this.driverClassName = readConfig("DB_DRIVER", "db.driver", DEFAULT_DRIVER);
        this.url = readConfig("DB_URL", "db.url", DEFAULT_URL);
        this.user = readConfig("DB_USER", "db.user", DEFAULT_USER);
        this.password = readConfig("DB_PASSWORD", "db.password", DEFAULT_PASSWORD);

        boolean loaded = false;
        try {
            Class.forName(driverClassName);
            loaded = true;
        } catch (ClassNotFoundException e) {
            loaded = tryLoadDriverFromProjectJar();
            if (!loaded) {
                System.err.println("Khong tim thay JDBC driver: " + driverClassName);
                System.err.println("Da thu nap MySQL Connector/J tu thu muc project nhung that bai.");
            }
        }
        this.driverLoaded = loaded;
    }

    public static synchronized DatabaseConnectionManager getInstance() {
        if (instance == null) {
            instance = new DatabaseConnectionManager();
        }
        return instance;
    }

    public Connection getConnection() {
        if (!driverLoaded) {
            return null;
        }

        try {
            return DriverManager.getConnection(url, user, password);
        } catch (SQLException e) {
            System.err.println("Khong the ket noi database.");
            System.err.println("URL: " + url);
            System.err.println("Chi tiet: " + e.getMessage());
            return null;
        }
    }

    public Connection requireConnection() throws SQLException {
        Connection connection = getConnection();
        if (connection == null) {
            throw new SQLException("Khong the tao ket noi den database. Kiem tra JDBC driver va thong tin DB.");
        }
        return connection;
    }

    private String readConfig(String envKey, String propertyKey, String defaultValue) {
        String envValue = System.getenv(envKey);
        if (envValue != null && !envValue.isBlank()) {
            return envValue;
        }

        String propertyValue = System.getProperty(propertyKey);
        if (propertyValue != null && !propertyValue.isBlank()) {
            return propertyValue;
        }

        return defaultValue;
    }

    private boolean tryLoadDriverFromProjectJar() {
        String[] candidates = {
                "src/lib/mysql-connector-j-9.6.0.jar",
                "lib/mysql-connector-j-9.6.0.jar",
                "out/production/FLASHSALE/lib/mysql-connector-j-9.6.0.jar"
        };

        for (String candidate : candidates) {
            File jarFile = new File(candidate);
            if (!jarFile.exists()) {
                continue;
            }

            try {
                URL jarUrl = jarFile.toURI().toURL();
                URLClassLoader classLoader = new URLClassLoader(new URL[]{jarUrl}, getClass().getClassLoader());
                Class<?> driverClass = Class.forName(driverClassName, true, classLoader);
                Driver driver = (Driver) driverClass.getDeclaredConstructor().newInstance();
                DriverManager.registerDriver(new DriverShim(driver));
                System.out.println("Da nap JDBC driver tu: " + jarFile.getPath());
                return true;
            } catch (Exception ex) {
                System.err.println("Khong the nap JDBC driver tu file: " + jarFile.getPath());
                System.err.println("Chi tiet: " + ex.getMessage());
            }
        }

        return false;
    }

    private static final class DriverShim implements Driver {
        private final Driver driver;

        private DriverShim(Driver driver) {
            this.driver = driver;
        }

        @Override
        public Connection connect(String url, Properties info) throws SQLException {
            return driver.connect(url, info);
        }

        @Override
        public boolean acceptsURL(String url) throws SQLException {
            return driver.acceptsURL(url);
        }

        @Override
        public DriverPropertyInfo[] getPropertyInfo(String url, Properties info) throws SQLException {
            return driver.getPropertyInfo(url, info);
        }

        @Override
        public int getMajorVersion() {
            return driver.getMajorVersion();
        }

        @Override
        public int getMinorVersion() {
            return driver.getMinorVersion();
        }

        @Override
        public boolean jdbcCompliant() {
            return driver.jdbcCompliant();
        }

        @Override
        public Logger getParentLogger() throws SQLFeatureNotSupportedException {
            return driver.getParentLogger();
        }
    }
}
