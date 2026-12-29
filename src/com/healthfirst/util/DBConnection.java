package com.healthfirst.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DBConnection {

    // MySQL connection details
    private static final String URL =
            "jdbc:mysql://localhost:3306/healthfirst_pims"
            + "?useSSL=false"
            + "&allowPublicKeyRetrieval=true"
            + "&serverTimezone=Africa/Johannesburg";

    private static final String USER = "root";
    private static final String PASSWORD = "Baden123*";

    // Private constructor prevents creating objects from this class
    private DBConnection() {
    }

    /**
     * Creates and returns a connection to the HealthFirst PIMS database.
     */
    public static Connection getConnection() throws SQLException {

        try {
            // Load MySQL JDBC Driver
            Class.forName("com.mysql.cj.jdbc.Driver");

        } catch (ClassNotFoundException e) {

                throw new SQLException(
                    "MySQL JDBC Driver was not found. "
                    + "Make sure MySQL Connector/J is added to your project.",
                    e
                );
        }

        try {

            Connection connection =
                    DriverManager.getConnection(URL, USER, PASSWORD);

            System.out.println("Database connection successful!");

            return connection;

        } catch (SQLException e) {

            System.err.println("Database connection failed!");
            System.err.println("Error: " + e.getMessage());

            throw e;
        }
    }

    /**
     * Tests whether the database connection is working.
     */
    public static boolean testConnection() {

        try (Connection connection = getConnection()) {

            return connection != null && !connection.isClosed();

        } catch (SQLException e) {

            System.err.println(
                    "Database connection test failed: "
                    + e.getMessage()
            );

            return false;
        }
    }
}

