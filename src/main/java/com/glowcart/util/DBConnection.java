
package com.glowcart.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DBConnection {

    private static final Properties SETTINGS = new Properties();

    static {
        try (InputStream file = DBConnection.class.getClassLoader()
                .getResourceAsStream("db.properties")) {

            if (file != null) {
                SETTINGS.load(file);
            }

            Class.forName("com.mysql.cj.jdbc.Driver");

        } catch (IOException | ClassNotFoundException e) {
            throw new IllegalStateException("Database settings could not be loaded", e);
        }
    }

    private DBConnection() {
    }

    public static Connection getConnection() throws SQLException {

        String url = System.getenv("DB_URL");
        String user = System.getenv("DB_USER");
        String password = System.getenv("DB_PASSWORD");

        if (url == null || url.isBlank()) {
            url = SETTINGS.getProperty("db.url");
        }

        if (user == null || user.isBlank()) {
            user = SETTINGS.getProperty("db.user");
        }

        if (password == null || password.isBlank()) {
            password = SETTINGS.getProperty("db.password");
        }

        return DriverManager.getConnection(url, user, password);
    }
}
