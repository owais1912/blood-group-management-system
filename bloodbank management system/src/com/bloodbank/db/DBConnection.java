package com.bloodbank.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * DBConnection — connects Java to MySQL using JDBC.
 * Edit the DB_PASSWORD field before running.
 */
public class DBConnection {

    private static final String DB_URL      = "jdbc:mysql://localhost:3306/bloodbank_db" +
                                              "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String DB_USER     = "root";
    private static final String DB_PASSWORD = "your_password_here"; // <-- CHANGE THIS

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("MySQL JDBC Driver not found! Add mysql-connector.jar to /lib", e);
        }
    }

    private DBConnection() {}

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }
}
