package model;

import java.sql.*;

public class DBConnection {
    private static final String URL  = "jdbc:mysql://localhost:3306/island_booking";
    private static final String USER = "island_app";
    private static final String PASS = "p@ssword"; // group password

    public static Connection get() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }
}
