package com.example.javalearn.controllers;

import com.example.javalearn.dao.LessonProgressDAO;
import com.example.javalearn.database.DBConnection;
import com.example.javalearn.models.*;
import com.example.javalearn.utils.CodeRunner;
import com.example.javalearn.utils.CurrentUser;
import com.example.javalearn.utils.LessonDataLoader;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.List;

public class LessonDetailController {

    @FXML private ScrollPane scrollPane;
    @FXML private VBox contentContainer;
    @FXML private Label lessonTitleLabel;
    @FXML private Button backButton;
    @FXML private Button prevButton;
    @FXML private Button nextButton;

    private List<Lesson> allLessons;
    private List<Lesson> sectionLessons;
    private Lesson currentLesson;

    private int currentLessonIndex = 0;
    private int subtopicIndex = 0;
    private String currentSection;

    private int userId;
    private int lessonId;
    private Section section;

    @FXML
    public void initialize() {

        LessonWrapper wrapper = LessonDataLoader.loadLessons();

        if (wrapper != null && wrapper.getSections() != null) {
            allLessons = wrapper.getSections()
                    .stream()
                    .flatMap(section -> section.getLessons().stream())
                    .toList();
        }

        userId = CurrentUser.getId();

        // Auto-wrap text on resize
        if (scrollPane != null) {
            scrollPane.widthProperty().addListener((obs, oldVal, newVal) -> {
                double width = newVal.doubleValue() - 60;
                contentContainer.getChildren().forEach(node -> {
                    if (node instanceof VBox vbox) {
                        vbox.getChildren().forEach(inner -> {
                            if (inner instanceof Text t) t.setWrappingWidth(width);
                            else if (inner instanceof TextArea area) area.setPrefWidth(width);
                        });
                    }
                });
            });
        }
    }

    // Receives selected lesson + section list
    public void setLessons(Lesson selectedLesson, List<Lesson> lessonsInSection) {

        this.sectionLessons = lessonsInSection;
        this.currentLesson = selectedLesson;
        this.currentLessonIndex = sectionLessons.indexOf(selectedLesson);
        this.lessonId = selectedLesson.getId();

        loadSavedProgress();
        showLessonPage();
        updateButtonStates();
    }

    // Load visited subtopics from DB
    private void loadSavedProgress() {
        try (Connection conn = DBConnection.getConnection()) {

            String sql = "SELECT subtopic_index FROM subtopic_progress WHERE user_id=? AND lesson_id=?";
            PreparedStatement stmt = conn.prepareStatement(sql);

            stmt.setInt(1, userId);
            stmt.setInt(2, lessonId);

            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                int index = rs.getInt("subtopic_index");
                if (index < currentLesson.getSubtopics().size()) {
                    currentLesson.getSubtopics().get(index).setCompleted(true);
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    // Display lesson contents
    private void showLessonPage() {

        lessonTitleLabel.setText(currentLesson.getTitle());
        contentContainer.getChildren().clear();

        List<Subtopic> subtopics = currentLesson.getSubtopics();

        for (int i = 0; i < subtopics.size(); i++) {

            Subtopic sub = subtopics.get(i);
            int subIndex = i;

            VBox box = new VBox(8);
            box.setPadding(new Insets(15));
            box.setFillWidth(true);

            box.setStyle("""
                -fx-background-color: #ffffff; 
                -fx-background-radius: 10; 
                -fx-border-color: #e0e0e0; 
                -fx-border-radius: 10;
            """);

            Label title = new Label(sub.getTitle());

            if (sub.getTitle().equalsIgnoreCase("note") ||
                    sub.getTitle().equalsIgnoreCase("conclusion")) {

                box.setStyle("-fx-background-color: lightyellow;");

                if (sub.getDescription() != null) {
                    Text desc = new Text(sub.getDescription());
                    desc.setStyle("-fx-font-size: 14px;");
                    desc.setWrappingWidth(scrollPane.getWidth() - 60);
                    box.getChildren().add(desc);
                }

            } else {

                title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
                box.getChildren().add(title);

                if (sub.getDescription() != null) {
                    Text desc = new Text(sub.getDescription());
                    desc.setStyle("-fx-font-size: 14px;");
                    desc.setWrappingWidth(scrollPane.getWidth() - 60);
                    box.getChildren().add(desc);
                }
            }

            // Track visited subtopic
            box.setOnMouseEntered(ev -> {
                LessonProgressDAO.markSubtopicVisited(userId, lessonId, subIndex);
                updateButtonStates();
            });

            // Points
            if (sub.getPoints() != null) {
                for (Point p : sub.getPoints()) {

                    VBox pointBox = new VBox(3);
                    pointBox.setPadding(new Insets(5, 10, 5, 10));

                    Label pointTitle = new Label(p.getTitle());
                    pointTitle.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");

                    Text pointDesc = new Text(p.getDescription());
                    pointDesc.setStyle("-fx-font-size: 13px;");
                    pointDesc.setWrappingWidth(scrollPane.getWidth() - 80);

                    pointBox.getChildren().addAll(pointTitle, pointDesc);
                    box.getChildren().add(pointBox);
                }
            }

            // Syntax box
            if (sub.getSyntax() != null) {
                Label codeLabel = new Label("Syntax:");
                codeLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");

                TextArea codeArea = new TextArea(sub.getSyntax());
                codeArea.setPrefHeight(200);
                codeArea.setStyle("""
                    -fx-font-family: Consolas;
                    -fx-font-size: 13px;
                    -fx-control-inner-background: #1e1e1e;
                    -fx-text-fill: #00ff99;
                """);

                box.getChildren().addAll(codeLabel, codeArea);
            }

            // Code Example
            if (sub.getCode() != null) {

                Label codeLabel = new Label("Code Example:");
                codeLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");

                TextArea codeArea = new TextArea(sub.getCode());
                codeArea.setPrefHeight(200);
                codeArea.setStyle("""
                    -fx-font-family: Consolas;
                    -fx-font-size: 13px;
                    -fx-control-inner-background: #1e1e1e;
                    -fx-text-fill: #00ff99;
                """);

                TextArea outputArea = new TextArea();
                outputArea.setPrefHeight(120);
                outputArea.setEditable(false);

                Button runButton = new Button("▶ Run Code");
                runButton.setStyle("""
                    -fx-background-color: #2ecc71;
                    -fx-text-fill: white;
                    -fx-font-weight: bold;
                    -fx-padding: 5 15;
                    -fx-background-radius: 5;
                """);

                runButton.setOnAction(e ->
                        outputArea.setText(CodeRunner.runJavaCode(codeArea.getText()))
                );

                box.getChildren().addAll(codeLabel, codeArea, runButton, outputArea);
            }

            contentContainer.getChildren().add(box);
        }

        scrollPane.setVvalue(0);
        updateButtonStates();
    }

    private boolean allSubtopicsCompleted() {
        return currentLesson.getSubtopics()
                .stream()
                .allMatch(Subtopic::isCompleted);
    }


    private void updateButtonStates() {
        prevButton.setDisable(currentLessonIndex == 0);

        boolean isLastLesson = currentLessonIndex >= sectionLessons.size() - 1;

        if(!isLastLesson) {
            nextButton.setText("Next ⏭️");
        } else {
            nextButton.setText("Finish");
        }
        nextButton.setDisable(false);
            }


    @FXML
    private void handleNextLesson() {
        if (currentLessonIndex < sectionLessons.size() - 1) {
            currentLessonIndex++;
            currentLesson = sectionLessons.get(currentLessonIndex);
            lessonId = currentLesson.getId();

            LessonProgressDAO.saveResumePoint(userId, lessonId, 0);
            showLessonPage();

        } else {

                showCompleteMessage();

        }
    }

    @FXML
    private void handlePreviousLesson() {
        if (currentLessonIndex > 0) {
            currentLessonIndex--;
            currentLesson = sectionLessons.get(currentLessonIndex);
            lessonId = currentLesson.getId();

            LessonProgressDAO.saveResumePoint(userId, lessonId, 0);
            showLessonPage();
        }
    }


    private void showCompleteMessage() {

        LessonProgressDAO.markLessonCompleted(userId, lessonId);

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Course Completed");
        alert.setHeaderText("Congratulations!");
        alert.setContentText("You have completed: " + currentLesson.getTitle());


        var result = alert.showAndWait();
        if (result.get() == ButtonType.OK){
            backButton.setOnAction(this::handleBackButton);
        }
    }


    @FXML
    private void handleBackButton(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/javalearn/views/lessons.fxml"));
            StackPane page = loader.load();

            LessonsController controller = loader.getController();
            controller.openSection(currentSection);

            StackPane contentArea = (StackPane) ((Node) event.getSource())
                    .getScene().lookup("#contentArea");

            contentArea.getChildren().setAll(page);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void setCurrentSection(String section) {
        this.currentSection = section;
    }
    public void setCurrentSection(Section section){
        this.section = section;
        this.currentSection = section.getTitle();
    }

    public void jumpToSubtopic(int nextSubtopicIndex) {
        showLessonPage();
        if(nextSubtopicIndex >= 0 && nextSubtopicIndex < contentContainer.getChildren().size()){
            Node target = contentContainer.getChildren().get(nextSubtopicIndex);
            double y = target.getBoundsInParent().getMinY();
            Platform.runLater(() -> scrollPane.setVvalue(y / contentContainer.getHeight()));
        }
    }
}
