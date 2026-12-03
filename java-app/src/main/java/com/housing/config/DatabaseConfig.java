package com.housing.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Database connection settings, read from environment variables so no
 * credentials live in the code:
 *
 *   DB_URL       (default: jdbc:mysql://localhost:3306/student_housing)
 *   DB_USER      (default: root)
 *   DB_PASSWORD  (default: empty, the local XAMPP/MySQL default)
 *
 * Each value can also be passed as a JVM system property with the same name
 * (for example -DDB_PASSWORD=...), which is handy when running inside Tomcat.
 */
public class DatabaseConfig {
    private static final String URL = setting("DB_URL", "jdbc:mysql://localhost:3306/student_housing");
    private static final String USER = setting("DB_USER", "root");
    private static final String PASSWORD = setting("DB_PASSWORD", "");

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("MySQL JDBC driver not found on the classpath", e);
        }
    }

    private DatabaseConfig() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    private static String setting(String name, String fallback) {
        String value = System.getProperty(name);
        if (value == null || value.isEmpty()) {
            value = System.getenv(name);
        }
        return (value == null || value.isEmpty()) ? fallback : value;
    }
}
