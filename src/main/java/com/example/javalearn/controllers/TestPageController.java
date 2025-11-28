package com.example.javalearn.controllers;

import com.example.javalearn.dao.ScoreDAO;
import com.example.javalearn.models.Question;
import com.example.javalearn.models.Quiz;
import com.example.javalearn.models.User;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;

import java.util.*;

public class TestPageController {

    @FXML private VBox quizContainer;
    @FXML private ScrollPane scrollPane;

    private User currentUser; // will be passed from QuizzesController
    private Quiz currentQuiz;

    private Map<Question, String> userAnswers = new HashMap<>();
    private List<Question> random = new LinkedList<>();

    // Must be called to set user before showing results
    public void setCurrentUser(User user) {
        this.currentUser = user;
    }

    public void loadQuiz(Quiz quiz) {
        this.currentQuiz = quiz;
        displayQuestions();
    }
    int number = 1;
    private void displayQuestions() {
        quizContainer.getChildren().clear();

        Random randomQuestion = new Random();
        Collections.shuffle(currentQuiz.getQuestions());
        List<Question> randomQuestions = currentQuiz.getQuestions().subList(0, 20);

        for (Question question : randomQuestions) {
            random.add(question);
            VBox card = new VBox();
            card.setSpacing(10);
            card.prefHeight(500);
            card.setStyle("""
                    -fx-background-color: white;
                    -fx-padding: 15;
                    -fx-background-radius: 12;
                    -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 4, 0, 0, 2);
                    """);

            Label qLabel = new Label(number + ". " + question.getQuestion());
            qLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; ");
            card.getChildren().add(qLabel);

            // Code Example
            if (question.getCode() != null) { ///  also child of subtopic in json file
                Text codeArea = new Text(question.getCode());
                codeArea.setStyle("-fx-font-family: 'Consolas'; -fx-font-size: 13px; -fx-text-fill: black; -fx-background-color: gray;");
                card.getChildren().add(codeArea);
            }

            if (question.getChoices() != null) {
                for (String choice : question.getChoices()) {
                    Button choiceBtn = new Button(choice);
                    choiceBtn.setStyle("""
                            -fx-background-color: #3498db;
                            -fx-text-fill: white;
                            -fx-padding: 6 10;
                            -fx-background-radius: 8;
                            """);

                    choiceBtn.setOnAction(e -> {
                        userAnswers.put(question, choice);
                        // Reset buttons
                        card.getChildren().stream()
                                .filter(node -> node instanceof Button)
                                .forEach(node -> node.setStyle("""
                                        -fx-background-color: #3498db;
                                        -fx-text-fill: white;
                                        -fx-padding: 6 10;
                                        -fx-background-radius: 8;
                                        """));
                        // Highlight selected
                        choiceBtn.setStyle("""
                                -fx-background-color: #62c7de;
                                -fx-text-fill: white;
                                -fx-padding: 6 10;
                                -fx-background-radius: 8;
                                """);
                    });

                    card.getChildren().add(choiceBtn);
                }
            }

            quizContainer.getChildren().add(card);
            number = number + 1;
        }

        // Submit button
        Button submitBtn = new Button("Submit Quiz");
        submitBtn.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white; -fx-padding: 10 20;");
        submitBtn.setOnAction(e -> showResult());
        quizContainer.getChildren().add(submitBtn);
    }

    int count = 1;
    private void showResult() {
        if (currentUser == null) {
            System.out.println("Error: currentUser is null!");
            return;
        }

        quizContainer.getChildren().clear();
        int correctCount = 0;
        int totalQuestions = currentQuiz.getQuestions().size();

        // Header
        VBox header = new VBox(5);
        Label nameLabel = new Label("User: " + currentUser.getFullName());
        Label quizLabel = new Label("Quiz: " + currentQuiz.getTitle());
        Label scoreLabel = new Label();
        header.getChildren().addAll(nameLabel, quizLabel, scoreLabel);
        quizContainer.getChildren().add(header);

        // Questions with answers
        for (Question question : random) {

            VBox card = new VBox(10);
            card.setStyle("""
                    -fx-background-color: white;
                    -fx-padding: 15;
                    -fx-background-radius: 12;
                    -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 4, 0, 0, 2);
                    """);

            Label qLabel = new Label(count + " " + question.getQuestion());
            qLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
            card.getChildren().add(qLabel);


            String userAnswer = userAnswers.get(question);
            for (String choice : question.getChoices()) {
                Label choiceLabel = new Label(choice);
                choiceLabel.setStyle("-fx-padding: 5 0 5 0;");

                if (choice.equals(question.getAnswer())) {
                    choiceLabel.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-padding: 5;");
                    qLabel.setText(count + " " + question.getQuestion() + "Correct");
                    qLabel.setStyle("-fx-text-fill: green");
                } else if (choice.equals(userAnswer)) {
                    choiceLabel.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-padding: 5;");
                    qLabel.setText(count + " " + question.getQuestion() + "Wrong");
                    qLabel.setStyle("-fx-text-fill: red");
                }

                card.getChildren().add(choiceLabel);
            }

            if (question.getAnswer().equals(userAnswer)) correctCount++;

            quizContainer.getChildren().add(card);
            count++;
        }

        scoreLabel.setText("Score: " + correctCount + " / " + totalQuestions / 2);

        // Save to DB
        ScoreDAO scoreDAO = new ScoreDAO();
        scoreDAO.saveScore(currentUser.getId(), currentQuiz.getTitle(), correctCount, totalQuestions / 2);
    }
}
