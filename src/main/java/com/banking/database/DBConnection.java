package com.banking.database;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

// Opens MySQL connections using the login details stored in db.properties.
public class DBConnection {

    public static Connection getConnection() throws SQLException {

        // 1. Make an empty "settings reader"
        Properties props = new Properties();

        // 2. Open db.properties and load it into the reader
        try (InputStream input = DBConnection.class.getClassLoader().getResourceAsStream("db.properties")) {
            props.load(input);
        } catch (IOException e) {
            throw new SQLException("Could not read db.properties", e);
        }

        // 3. Pull out the 3 values by their names
        String url = props.getProperty("db.url");
        String username = props.getProperty("db.username");
        String password = props.getProperty("db.password");

        // 4. Same as before: connect
        return DriverManager.getConnection(url, username, password);
    }
}




//package com.banking.database;
//
//import java.sql.Connection;
//import java.sql.DriverManager;
//import java.sql.SQLException;
//
//// Database helper: opens connections to the MySQL banking database.
//public class DBConnection {
//
//    private static final String URL = "jdbc:mysql://localhost:3306/banking_db?useSSL=false&allowPublicKeyRetrieval=true";
//    private static final String USERNAME = "root";
//    private static final String PASSWORD = "MySQL$$34";
//
//    // Opens and returns a MySQL connection using the configured URL and credentials; throws SQLException on failure.
//    public static Connection getConnection() throws SQLException {
//        return DriverManager.getConnection(URL, USERNAME, PASSWORD);
//    }
//}