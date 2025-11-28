package com.example.javalearn.dao;

import com.example.javalearn.database.DBConnection;
import com.example.javalearn.models.User;
import com.example.javalearn.utils.PasswordUtils;

import java.sql.Connection;  /// active link to database
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;


public class UserDAO {
    /// method use to register new user
    public boolean registerUser(User user){
        String sql = "INSERT INTO users (full_name, username, email, password) VALUES (?, ?, ?, ?)"; /// sql insert statement to add new user | ? are placeholders for actual data
        try (Connection conn = DBConnection.getConnection(); /// This will connect java program to database
             PreparedStatement stmt = conn.prepareStatement(sql)) { /// conn.prepareStatement() this prepares the sql statement with placeholders (?), allowing to insert a values

           /// this will replace all the question mark in the sql and it automatically converts java string into sql safe text
            stmt.setString(1, user.getFullName());
            stmt.setString(2, user.getUsername());
            stmt.setString(3, user.getEmail());
            stmt.setString(4, user.getPassword());

            stmt.executeUpdate(); /// this will execute the statement
            return true;
        } catch (SQLException e){ /// if anything fails it print the error and return false and it means that registration was not successfully registered
            e.printStackTrace();
            return false;
        }
    }

    public User loginUser(String username, String password){
        String sql = "SELECT * FROM users WHERE username = ?"; /// matching data for username from the database
        try (Connection conn = DBConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql)){

            stmt.setString(1, username);

            ResultSet rs = stmt.executeQuery(); /// executes a select query and returns a result set ( the rows returned from the database)

            if (rs.next()){ /// if true the username was existing
                String hashedPassword = rs.getString("password"); /// retrieve the hashed password from the database

                // use passwordUtils to check password
                if (PasswordUtils.checkPassword(password, hashedPassword)){ /// check the entered password with the stored hashed using the passwordUtils
                    ///  if password is correct
                    return new User(
                            rs.getInt("id"),
                            rs.getString("full_name"),
                            rs.getString("username"),
                            rs.getString("email"),
                            hashedPassword
                    );
                } else {
                    return null; /// if login failure
                }

            }
        } catch (SQLException e){
            e.printStackTrace(); /// print any errors then return null
        }
        return null;
    }


}
