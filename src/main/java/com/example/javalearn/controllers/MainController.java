package com.example.javalearn.controllers;

import com.example.javalearn.models.QuizSection;
import com.example.javalearn.models.User;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;

import java.awt.event.ActionEvent;
import java.io.IOException;
import java.util.*;

import javafx.animation.TranslateTransition;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;

public class MainController {
    @FXML private Button btnLogout;
    //@FXML are connection points to the design defined in the fxml
    @FXML
    private Button btnDashboard, btnPractice, btnQuizzes, btnProgress, btnToggle;

    @FXML private ComboBox<String> sectionDropdown;

    @FXML
    private StackPane contentArea;

    @FXML
    private VBox sidebar;

    @FXML
    private Label logo;
    boolean isCollapsed = false;
    private String username;

    private final Map<Button, String> btnLabels = new HashMap<>();
    private User loggedInUser;

    // initialize() method runs automatically when the fxml is loaded and sets up event handlers
    @FXML
    public void initialize() throws IOException {
        // it immediately calls loadPage() method to show the default starting screen
        loadPage("dashboard.fxml");
        // when the user click the button btnDashboard, btnLesson, btnPractice, btnQuizzes, ito show the screen
        btnDashboard.setOnAction(e -> loadDashboardPage("dashboard.fxml"));
//        btnLessons.setOnAction(e -> loadPage("lessons.fxml"));
        btnPractice.setOnAction(e -> loadPage("practiceSection.fxml"));
        btnQuizzes.setOnAction(e -> loadQuizPage("quizzes.fxml"));
        btnLogout.setOnAction(e -> loadLogInPage("login.fxml"));

        // Maps each button to a label text and icon.
        //Used when toggling sidebar (showing full text or just emoji).
        btnLabels.put(btnDashboard, "\uD83C\uDFE0 Dashboard");
        btnLabels.put(btnPractice, "💻 Practice");
        btnLabels.put(btnQuizzes, "🧩 Quizzes");
        btnLabels.put(btnLogout, "🔙 Logout");

        // populate comboBox
        sectionDropdown.getItems().addAll("Java Fundamentals","Java Methods", "Object-Oriented Programming(OOP)");

        ///When the user selects an item in the dropdown, it loads the related lessons page by calling loadLessonsBySection().
        /// handle section selection,
        sectionDropdown.setOnAction(event -> {
            String selected = sectionDropdown.getValue();
            if (selected != null){
                loadLessonsBySection(selected);
            }
        });

        ///sidebar toggle button, clicking the toggle button collapse or expands
        btnToggle.setOnAction(event -> toggleSidebar());
        System.out.println("FXML Path: " + getClass().getResource("/com/example/javalearn/views/dashboard.fxml"));
    }

    ///  this method toggleSidebar will execute when btnToggle is clicked
    private void toggleSidebar() {
        double targetWidth = isCollapsed ? 217 : 60; /// sets the sidebar's new width 217px expanded and 60px when collapsed

        /// creates an animation over 300 milliseconds
        /// smoothly adjust sidebar width and shifts content area accordingly
        Timeline timeline = new Timeline(
                new KeyFrame(Duration.millis(300),
                        new KeyValue(sidebar.prefWidthProperty(), targetWidth),
                        new KeyValue(contentArea.layoutXProperty(), targetWidth)
                )
        );
        timeline.play();

        /// Button and logo text toggling (unchanged)
        /// updates button text and logo
        btnLabels.forEach((btn, text) -> {
            if (isCollapsed) {
                logo.setText("🍵JavaLearn"); /// show full label when expanded
                btn.setText(text);
            } else {
                String icon = text.split(" ")[0]; ///split to get the first character and show only first character or the icon when collapse
                logo.setText("");
                btn.setText(icon);
            }
        });

        ///  flips the boolean for the next toggle
        ///  when the sidebar is collapse set to not collapse in order to check to next action when the user click the toggle button identify if it was collapse
        isCollapsed = !isCollapsed;

    }


    private void loadLessonsBySection(String sectionName) {
        try{
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/javalearn/views/lessons.fxml"));
            javafx.scene.Parent lessonsView = loader.load();

            ///  access the controller of lessons.fxml and calls its method openSection() to pass the selected section name
            LessonsController controller = loader.getController();
            controller.openSection(sectionName);

            ///  displays the lessons page inside the main content area
            contentArea.getChildren().setAll(lessonsView);

        } catch (IOException e){ /// prints any file loading errors
            e.printStackTrace();
        }
    }


    // load dashboard be default
/// reusable method for loading different fxml pages into content area
/// example loadPage("dashboard.fxml") replaces the content with the dashboard view
    public void loadPage(String fxml){
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/javalearn/views/" + fxml));
            javafx.scene.Parent view = loader.load();
            contentArea.getChildren().setAll(view);
        }catch (IOException e){
            e.printStackTrace();
        }
    }
    private void loadQuizPage(String fxml){
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/javalearn/views/" + fxml));
            javafx.scene.Parent view = loader.load();
            QuizzesController controller = loader.getController();
            controller.setLoggedInUser(loggedInUser);
            contentArea.getChildren().setAll(view);
        } catch (Exception e){
            e.printStackTrace();
        }
    }
    private void  loadDashboardPage(String fxml){
        try{
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/javalearn/views/" + fxml));

            javafx.scene.Parent view = loader.load();

            DashBoardController controller = loader.getController();
            controller.setLoggedInUser(loggedInUser);  // <-- critical
            controller.updateDashboard();

            contentArea.getChildren().setAll(view);
        } catch (Exception e){
            e.printStackTrace();
        }

    }

    private void loadLogInPage(String fxml){
            javafx.scene.control.Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("LOGOUT");
            alert.setHeaderText("Logout account?");
            alert.setContentText("Are you sure you want to logout?");

            var result = alert.showAndWait();

            if(result.isEmpty() || result.get() != ButtonType.OK){
                return;
            }
        try{
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/javalearn/views/" + fxml));
            Scene scene = new Scene(loader.load());
            Stage stage = (Stage) contentArea.getScene().getWindow();
            stage.setScene(scene);
            stage.show();
        } catch (Exception e){
            e.printStackTrace();
        }
    }


    public void setLoggedInUser(User user){
        this.loggedInUser = user;
        System.out.println("MainController received user: " + user.getUsername());
    }
}
