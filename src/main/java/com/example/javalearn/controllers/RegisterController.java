package com.example.javalearn.controllers;

import com.example.javalearn.dao.UserDAO; /// data access object - this is the file where communicate the database to add or check users
import com.example.javalearn.models.User;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.TextField;
import javafx.scene.control.PasswordField;
import javafx.stage.Stage;

import javafx.event.ActionEvent;
import javafx.scene.control.Label;

import com.example.javalearn.utils.PasswordUtils;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;

public class RegisterController {
    @FXML private TextField fullNameField;
    @FXML private TextField usernameField;
    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private Label statusLabel;

    private final UserDAO userDAO = new UserDAO();

    @FXML
    private void handleRegister(ActionEvent event) throws IOException {
        String fullName = fullNameField.getText();
        String username = usernameField.getText();
        String email = emailField.getText();
        String password = passwordField.getText();

        if(fullName.isEmpty() || username.isEmpty() || email.isEmpty() || password.isEmpty()){
            statusLabel.setText("Please fill in all fields.");
            return;
        }
        /// it hash the password in PasswordUtils class
        /// hashing turning a plain text into cypher text or to secure (unreadable text)
        String hashedPassword = PasswordUtils.hashPassword(password);

        User user = new User(0, fullName, username, email, hashedPassword);

        if (userDAO.registerUser(user)){
            statusLabel.setText("Register successfully");
            Stage stage = (Stage) fullNameField.getScene().getWindow(); /// get the current window refer to a username or Stage is jframe in java swing
            Scene scene = new Scene(FXMLLoader.load(getClass().getResource("/com/example/javalearn/views/login.fxml"))); /// scene is a panel in java swing
            stage.setScene(scene);
        } else {
            statusLabel.setText("Registration failed (username may already exist)");
        }

    }

    ///  this is method is connected to the fxml file then when the user click the button, this will take an action
    @FXML private void goToLogin(ActionEvent event) throws IOException {
        Stage stage = (Stage) fullNameField.getScene().getWindow(); /// get the current window refer to a username or Stage is jframe in java swing
        Scene scene = new Scene(FXMLLoader.load(getClass().getResource("/com/example/javalearn/views/login.fxml"))); /// scene is a panel in java swing
        stage.setScene(scene);
    }

}
