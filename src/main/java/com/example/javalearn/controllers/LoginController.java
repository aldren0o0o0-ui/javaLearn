package com.example.javalearn.controllers;

import com.example.javalearn.dao.UserDAO;
import com.example.javalearn.models.User;
import com.example.javalearn.utils.CurrentUser;
import com.example.javalearn.utils.LoggedInUser;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.control.Label;
import javafx.stage.Stage;

import java.awt.*;
import java.io.IOException;

public class LoginController {
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label statusLabel;

    private final UserDAO userDAO = new UserDAO();

    @FXML
    private void handleLogin(ActionEvent event) throws IOException {
        String username = usernameField.getText();
        String password = passwordField.getText();

        if (username.isEmpty() || password.isEmpty()){
            statusLabel.setText("Please fill in all fields!");
            return;
        }

       User user = userDAO.loginUser(username, password);
        if (user == null){
            statusLabel.setText("Invalid! User not found");
            return;

        }
        boolean isPasswordCorrect = com.example.javalearn.utils.PasswordUtils.checkPassword(password, user.getPassword());
        if (isPasswordCorrect){
            CurrentUser.setId(user.getId());

            LoggedInUser.setUser(user);
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/javalearn/views/main.fxml"));
            Scene scene = new Scene(loader.load());

            MainController mainController = loader.getController();
            mainController.setLoggedInUser(user);

            Stage stage = (Stage) usernameField.getScene().getWindow();
            stage.setScene(scene);
            stage.show();
        } else {
            statusLabel.setText("Invalid.Incorrect password.");
            return;
        }

    }

    @FXML
    public void goToRegister(ActionEvent event) {
        Stage stage = (Stage) usernameField.getScene().getWindow();
        Scene scene = null;
        try {
            scene = new Scene(FXMLLoader.load(getClass().getResource("/com/example/javalearn/views/register.fxml")));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        stage.setScene(scene);
    }
}
