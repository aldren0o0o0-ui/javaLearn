package com.example.javalearn.controllers;

import com.example.javalearn.dao.ScoreDAO;
import com.example.javalearn.models.Question;
import com.example.javalearn.models.Quiz;
import com.example.javalearn.models.QuizSection;
import com.example.javalearn.models.User;
import com.example.javalearn.utils.LoggedInUser;
import com.example.javalearn.utils.QuizLoader;
import com.google.gson.Gson;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.TilePane;
import javafx.scene.layout.VBox;

import javax.swing.text.html.ListView;
import java.awt.event.ActionEvent;
import java.io.InputStreamReader;
import java.util.List;

public class QuizzesController {
    public TilePane quizContainer;
    private List<Question> allQuiz;
    private User loggedInUser;

    // Inside QuizzesController.java

    @FXML
    public void initialize() {
        // 1. Load the data using the utility class
        QuizSection wrapper = QuizLoader.loadQuizzes();

        // 2. Check if the data loaded successfully and display it
        if (wrapper != null && wrapper.getQuizzes() != null) {
            // This is the correct method to call the display logic
            displayQuiz(wrapper);

            // This calculates 'allQuiz', but isn't used for displaying the main cards
            allQuiz = wrapper.getQuizzes().stream()
                    .flatMap(quiz -> quiz.getQuestions().stream())
                    .toList();
        } else {
            System.out.println("loaded unsuccessful");
        }
    }


     public void displayQuiz(QuizSection section){
        for(Quiz quiz : section.getQuizzes()){
            VBox quizCard = createCard(quiz);
            quizContainer.getChildren().addAll(quizCard);
        }
    }

    public VBox createCard(Quiz quiz){
        VBox card = new VBox();
        card.setSpacing(10);
        card.setStyle("""
            -fx-background-color: white;
            -fx-padding: 15;
            -fx-background-radius: 12;
            -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 4, 0, 0, 2);
        """);

        Label title = new Label(quiz.getTitle());
        title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        Label desc = new Label(quiz.getDescription());
        desc.setStyle("-fx-font-size: 13px;");
        desc.setWrapText(true);

        Button btn = new Button("Start Quiz");
        btn.setStyle("""
            -fx-background-color: green;
            -fx-font-size: 14px;
            -fx-text-fill: white;a
        """);

        btn.setOnAction(event -> openTestPage(event, quiz));

        card.getChildren().addAll(title, desc, btn);
        return card;
    }

    private void openTestPage(javafx.event.ActionEvent event, Quiz quiz) {

        if(loggedInUser == null){
            System.out.println("Error: loggedInUser is null"); return;
        }

        ScoreDAO scoreDAO = new ScoreDAO();
        Integer previousScore = scoreDAO.getUserScore(loggedInUser.getId(), quiz.getTitle());

        if (previousScore != null){
            javafx.scene.control.Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Retake Quiz?");
            alert.setHeaderText("You already completed this quiz");
            alert.setContentText("Do you want to retake it? Your previous score will be replaced");

            var result = alert.showAndWait();

            if(result.isEmpty() || result.get() != ButtonType.OK){
                return;
            }
        }

        try{
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/javalearn/views/testPage.fxml"));
            StackPane testArea = loader.load();

            TestPageController controller = loader.getController();
            controller.setCurrentUser(loggedInUser);
            controller.loadQuiz(quiz);

            StackPane contentArea = (StackPane) ((Node) event.getSource()).getScene().lookup("#contentArea");
            contentArea.getChildren().setAll(testArea);
//            quizContainer.getScene().setRoot(testArea);
        } catch (Exception e){
            e.printStackTrace();
        }
    }
    public void setLoggedInUser(User user){
        this.loggedInUser = user;
    }

}
