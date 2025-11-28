package com.example.javalearn.database;


import com.mysql.cj.jdbc.Driver;

import java.sql.Connection;
import java.sql.DriverManager;

public class DBConnection {
    private static final String DATABASE_URL = "jdbc:mysql://localhost:3306/javalearn_db";
    private static final String DATABASE_USER = "root";
    private static final String DATABASE_PASSWORD = "</lOqUIAs07>";

    private static Connection connection;

    // connect to mysql
    public static Connection getConnection() {
        try{
            if (connection == null || connection.isClosed()){
                Class.forName("com.mysql.cj.jdbc.Driver");
                connection = DriverManager.getConnection(DATABASE_URL, DATABASE_USER, DATABASE_PASSWORD);
                System.out.println("Connected to MySQL successfully");
            }
        } catch (Exception e){
            System.out.println("MySQL Connectin failed!");
            e.printStackTrace();
        }
        return connection;
    }
}
