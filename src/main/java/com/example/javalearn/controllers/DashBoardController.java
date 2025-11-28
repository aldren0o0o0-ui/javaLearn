
package com.example.javalearn.controllers;

import com.example.javalearn.dao.LessonProgressDAO;
import com.example.javalearn.database.DBConnection;
import com.example.javalearn.models.Lesson;
import com.example.javalearn.models.Section;
import com.example.javalearn.models.User;
import com.example.javalearn.utils.CurrentUser;
import com.example.javalearn.utils.LessonDataLoader;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.*;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;


public class DashBoardController {
    @FXML private Pane practiceCoding;
    @FXML private Pane jumpLastlessonCard;
    @FXML private StackPane quizPassedCard;
    @FXML private HBox quizPassedContainer;
    @FXML private Label closeQuizBtn;
    @FXML private VBox quizModal;

    @FXML private StackPane totalPointsCard;
    @FXML private VBox quizScoresContainer;
    @FXML private Label closeModalBtn;
    @FXML private VBox pointsModal;

    @FXML private Label totalPointsLabel;
    @FXML private Label quizzesPassedLabel;
    @FXML private Label overAllProgressText;
    @FXML private Label lessonsCompletedLabel;
    @FXML private ProgressBar overallProgress;

    private final int totalLessons = 3;
    private User loggedInUser;

    @FXML
    public void initialize() {
        System.out.println("DashboardController initialized");

        // Ensure dashboard updates on the JavaFX Application Thread
        Platform.runLater(this::updateDashboard);
        // Close modal button
        if (closeModalBtn != null && pointsModal != null) {
            closeModalBtn.setOnMouseClicked(e -> pointsModal.setVisible(false));
        }

        if (totalPointsCard != null) {
            totalPointsCard.setOnMouseClicked(this::showPointModal);
        }

/// quizzes pass card close
        if(closeQuizBtn != null && quizModal != null){
            closeQuizBtn.setOnMouseClicked(e -> quizModal.setVisible(false));
        }

        if(quizPassedCard != null){
            quizPassedCard.setOnMouseClicked(this::showQuizzesPassedModal);
        }

    }

    /**
     * Update all dashboard info
     */
    void updateDashboard() {
        int userId = CurrentUser.getId();
        if (userId <= 0) {
            System.out.println("No valid user logged in!");
            lessonsCompletedLabel.setText("0/" + totalLessons);
            quizzesPassedLabel.setText("0");
            totalPointsLabel.setText("0");
            overAllProgressText.setText("You've completed 0 out of " + totalLessons + " lessons");
            overallProgress.setProgress(0);
            return;
        }

        int completedLessons = getCompletedLessonCount(userId);
        lessonsCompletedLabel.setText(completedLessons + "/" + totalLessons);

        double progress = (double) completedLessons / totalLessons;
        overallProgress.setProgress(progress);

        overAllProgressText.setText(
                "You've completed " + completedLessons + " out of " + totalLessons + " lessons"
        );

        int totalPoints = calculateTotalPoints(userId);
        totalPointsLabel.setText(String.valueOf(totalPoints));

        int quizzesPassed = getQuizzesPassedCount(userId);
        quizzesPassedLabel.setText(String.valueOf(quizzesPassed));

        System.out.println("Dashboard updated: lessons=" + completedLessons +
                ", points=" + totalPoints + ", quizzesPassed=" + quizzesPassed);
    }

    /**
     * Get completed lesson count from DB
     */
    private int getCompletedLessonCount(int userId) {
        int count = 0;
        String sql = "SELECT COUNT(*) FROM lesson_completion WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) count = rs.getInt(1);

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return count;
    }

    /**
     * Get total points from DB
     */
    private int calculateTotalPoints(int userId) {
        int totalPoints = 0;
        String sql = "SELECT SUM(score) AS total FROM user_scores WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) totalPoints = rs.getInt("total");

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return totalPoints;
    }

    /**
     * Get number of quizzes passed
     */
    private int getQuizzesPassedCount(int userId) {
        int count = 0;
        String sql = "SELECT COUNT(*) FROM user_scores WHERE user_id = ? AND score >= total_questions * 0.5";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) count = rs.getInt(1);

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return count;
    }

    /**
     * Show modal with quiz scores
     */
    @FXML
    private void showPointModal(MouseEvent event) {
        if (quizScoresContainer == null || pointsModal == null) return;

        quizScoresContainer.getChildren().clear();
        int userId = CurrentUser.getId();
        if (userId <= 0) return;

        String sql = "SELECT quiz_title, score, total_questions FROM user_scores WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                String quizTitle = rs.getString("quiz_title");
                int score = rs.getInt("score");
                int totalQuestions = rs.getInt("total_questions");

                VBox quizBox = new VBox(2);
                quizBox.setStyle("-fx-background-color: #f5f5f5; -fx-padding: 8; -fx-background-radius: 8;");

                Label titleLabel = new Label(quizTitle);
                titleLabel.setStyle("-fx-font-weight: bold;");
                Label scoreLabel = new Label("Score: " + score + " / " + totalQuestions);

                quizBox.getChildren().addAll(titleLabel, scoreLabel);
                quizScoresContainer.getChildren().add(quizBox);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        pointsModal.setVisible(true);
    }

    public void setLoggedInUser(User user) {
        this.loggedInUser = user;

        if (user != null) {
            CurrentUser.setId(user.getId());  // ensure static ID matches
            System.out.println("Dashboard received user: " + user.getUsername());
        } else {
            System.out.println("Dashboard ERROR: user is null");
        }
    }

    @FXML private void showQuizzesPassedModal(MouseEvent mouseEvent) {
        System.out.println("Show Quizzes Modal");
        if(quizScoresContainer == null || quizModal == null) return;

        quizPassedContainer.getChildren().clear();
        int userId = CurrentUser.getId();
        if (userId <= 0) return;

        String sql = "SELECT quiz_title, score, total_questions FROM user_scores WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            System.out.println("Inside in try catch working");

            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                System.out.println("Inside in while loop is working");
                String quizTitle = rs.getString("quiz_title");
                int score = rs.getInt("score");
                int totalQuestions = rs.getInt("total_questions");

                VBox quizPassedBox = new VBox(2);
                quizPassedBox.setStyle("-fx-background-color: #f5f5f5; -fx-padding: 8; -fx-background-radius: 8;");

                System.out.println("Quiz title " + quizTitle);

                Label titleLabelQuiz = new Label(quizTitle);
                titleLabelQuiz.setStyle("-fx-font-weight: bold;");
                Label labelPassed = new Label("Passed");

                boolean isPassed = (score >= (totalQuestions * 0.5));
                System.out.println(isPassed);
                if(isPassed){
//                    labelPassed.setText("Passed");
                    System.out.println("Quiz title: " + quizTitle + " passed");
                    System.out.println("Score: " + score);
//                    labelPassed.setStyle("-fx-font-fill: green;");
                } else{
//                    labelPassed.setText("Failed");
                    System.out.println("Quiz title: " + quizTitle + " failed");
                    System.out.println("Score: " + score);
//                    labelPassed.setStyle("-fx-font-fill: red;");
                }


                quizPassedBox.getChildren().addAll(titleLabelQuiz, labelPassed);
                quizScoresContainer.getChildren().add(quizPassedBox);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        quizModal.setVisible(true);
    }


    // DashBoardController.java

    @FXML
    private void jumpToLastLesson(MouseEvent event) {
        int userId = CurrentUser.getId();
        if (userId <= 0) return;

        int nextLessonId = getNextUnfinishedLesson(userId);
        if (nextLessonId <= 0) {
            System.out.println("All lessons completed!");
            return;
        }

        int nextSubtopicIndex = LessonProgressDAO.getResumePoint(userId, nextLessonId);

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/javalearn/views/LessonDetail.fxml"));
            StackPane lessonPage = loader.load();

            LessonDetailController controller = loader.getController();

            // 1. Load the selected Lesson
            Lesson selectedLesson = LessonDataLoader.loadLessonById(nextLessonId);

            // --- START OF FIX ---
            // 2. Load all course data and find the parent Section (required for navigation)
            Section parentSection = LessonDataLoader.loadLessons().getSections().stream()
                    .filter(s -> s.getLessons().stream()
                            .anyMatch(l -> l.getId() == nextLessonId))
                    .findFirst()
                    .orElse(null);

            if (parentSection == null) {
                System.err.println("CRITICAL ERROR: Could not find parent section for lesson ID: " + nextLessonId);
                return; // Exit to prevent NPE
            }

            // 3. Use the found Section object to pass to the controller
            List<Lesson> lessonsInSection = parentSection.getLessons(); // Get the lesson list from the found section
            controller.setCurrentSection(parentSection); // Pass the entire Section object

            // --- END OF FIX ---

            controller.setLessons(selectedLesson, lessonsInSection);

            // Jump to the next unfinished subtopic
            controller.jumpToSubtopic(nextSubtopicIndex);

            // Add lesson page to main content area
            StackPane contentArea = (StackPane) ((Node) event.getSource())
                    .getScene().lookup("#contentArea");
            contentArea.getChildren().setAll(lessonPage);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private int getNextUnfinishedLesson(int userId) {
        String sql = "SELECT l.id " +
                "FROM lessons l " +
                "LEFT JOIN lesson_completion lc ON l.id = lc.lesson_id AND lc.user_id = ? " +
                "WHERE lc.id IS NULL " +
                "ORDER BY l.id ASC " +
                "LIMIT 1";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("id");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1; // all lessons completed
    }


    public void practicePage(MouseEvent mouseEvent) {
        try{
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/javalearn/views/practiceSection.fxml"));
            javafx.scene.Parent practicePage = loader.load();

            StackPane contentArea =(StackPane) ((Node) mouseEvent.getSource()).getScene().lookup("#contentArea");
            contentArea.getChildren().setAll(practicePage);


        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
