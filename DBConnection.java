
package com.bookexchange;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    // Database connection URL
    private static final String URL =
            "jdbc:h2:./database/bookexchange";

    private static final String USERNAME = "sa";
    private static final String PASSWORD = "";

    // Method to establish database connection
    public static Connection getConnection() throws SQLException {

        return DriverManager.getConnection(
                URL,
                USERNAME,
                PASSWORD
        );
    }
}
