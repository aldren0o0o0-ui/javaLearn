package com.example.javalearn.database;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

public class TestConnection {
    public static void main(String[] args){
        try (Connection conn = DBConnection.getConnection()){
            if (conn != null){
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery("SELECT NOW()");

                if (rs.next()){
                    System.out.println("Current MySQL Time " + rs.getString(1));
                }
            }
        } catch (Exception e){
            e.printStackTrace();
        }
    }
}
