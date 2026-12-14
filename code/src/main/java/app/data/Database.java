package app.data;

import app.AppConfig;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Database {

    private static final String URL = AppConfig.DB_URL;
    private static final String USER = AppConfig.DB_USER;
    private static final String PASSWORD = AppConfig.DB_PASS;

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
