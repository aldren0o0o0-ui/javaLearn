package com.example.javalearn.controllers;

import com.example.javalearn.models.Lesson; /// import models classes lesson, section and lesson wrapper
import com.example.javalearn.models.LessonWrapper;
import com.example.javalearn.models.Section;
import com.google.gson.Gson; /// it is a google library for parsing or analyzing the json data or converting between json text and java objects
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Button;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.io.InputStreamReader; /// reads data from json files stored in resource folder
public class LessonsController {

    public ScrollPane scrollPane; /// allows scrolling through lessons cards
    private Section selectedSection;

    @FXML
    private VBox lessonsContainer;  /// VBox components

    /// opens the lessons.json file from the resource/data/lessons.json file
    public void openSection(String sectionName) {
        /// uses try-with-resources to automatically close the file after reading
        try (InputStreamReader reader = new InputStreamReader(
                getClass().getResourceAsStream("/data/lessons.json")
        )) {
            ///  convert json data into a java object (in lessonWrapper)
            Gson gson = new Gson();
            LessonWrapper wrapper = gson.fromJson(reader, LessonWrapper.class);

            /// Find the section matching the name from the dropdown in  MainController
            selectedSection = wrapper.getSections().stream()
                    .filter(s -> s.getTitle().equalsIgnoreCase(sectionName))
                    .findFirst()
                    .orElse(null);

            ///  if the section was found, the lesson will display
            if (selectedSection != null) {
                displayLessons(selectedSection);

            } else { ///  else if it was not found, it will print Section not found in the console
                System.out.println("Section not found: " + sectionName);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /// display the lessons depending on the selected section
    public void displayLessons(Section section) {
        /// clear any old lessons before adding new ones
        lessonsContainer.getChildren().clear();

        /// displays section name and description at the top with a styles
        Label sectionTitle = new Label(section.getTitle());
        sectionTitle.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #2c3e50");
        Label sectionDescription = new Label(section.getDescription());
        sectionDescription.setStyle("-fx-font-size: 14px; -fx-text-fill: #555;");
        lessonsContainer.getChildren().addAll(sectionTitle, sectionDescription);

        /// for every lesson in the section, create a visual card to
        for (Lesson lesson : section.getLessons()) {
          VBox lessonCard = createLessonCard(lesson);
           lessonsContainer.getChildren().add(lessonCard); /// add to lessons container the created cards
        }
    }

    // create a card for every lesson
    private VBox createLessonCard(Lesson lesson){
        VBox card = new VBox();
        card.setSpacing(8);
        card.setStyle("""
            -fx-background-color: white;
            -fx-padding: 15;
            -fx-background-radius: 12;
            -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 4, 0, 0, 2);
        """);

        ///  title
        Label titleLabel = new Label("📘 " + lesson.getTitle());
        titleLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        ///  description
        Label descLabel = new Label(lesson.getDescription());
        descLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: #555;");
        descLabel.setWrapText(true);

        /// footer and create a open button
        HBox footer = new HBox(10);
        Label levelLabel = new Label(lesson.getLevel());
        levelLabel.setStyle("-fx-background-color: lightgreen; -fx-padding: 4 8; -fx-background-radius: 6; -fx-text-fill: #106a22; -fx-font-size: 12px;");
        Label timeLabel = new Label(lesson.getTime());
        timeLabel.setStyle("-fx-text-fill: #555; -fx-font-size: 12px;");

        Button openButton = new Button("›");
        openButton.setStyle("""
            -fx-background-color: transparent;
            -fx-font-size: 20px;
            -fx-font-weight: bold;
            -fx-padding-top: -10px;
        """);

        /// A “>” arrow button that opens the detailed view of this lesson when clicked.
        openButton.setOnAction(event -> openLessonDetail(event, lesson));

        /// combine all ui elements or components
        footer.getChildren().addAll(levelLabel, timeLabel, openButton);
        card.getChildren().addAll(titleLabel, descLabel, footer);
        return card;
    }

    /**
     * Open the lesson detail page when a button is clicked
     */
    private void openLessonDetail(ActionEvent event, Lesson selectedLesson) {
        try {
            /// loads the detailed lesson view
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/javalearn/views/LessonDetail.fxml"));
            StackPane lessonDetail = loader.load();

            /// Passes the selected object to the new view's controller or to the lesson detail controller in which the lessons are displayed
            LessonDetailController controller = loader.getController();
            controller.setLessons(selectedLesson, selectedSection.getLessons());

            // determine which section this lesson belongs to and read the lesson.json file again to find which section this lesson belongs
            InputStreamReader reader = new InputStreamReader(
                    getClass().getResourceAsStream("/data/lessons.json")
            );
            Gson gson = new Gson();
            LessonWrapper wrapper = gson.fromJson(reader, LessonWrapper.class);

            /// finds the section name for this lesson and updates the lesson detail page
            String section = wrapper.getSections().stream()
                    .filter(section1 -> section1.getLessons().stream()
                            .anyMatch(lesson -> lesson.getId() == selectedLesson.getId()))
                    .map(Section::getTitle)
                    .findFirst()
                    .orElse(null);

            controller.setCurrentSection(selectedSection.getTitle());

            /// replaces the main content area with lesson detail view dynamically
            StackPane contentArea = (StackPane) ((Node) event.getSource())
                    .getScene().lookup("#contentArea");
            contentArea.getChildren().setAll(lessonDetail);
        } catch (Exception e) { ///  print any loading or parsing/analyzing errors
            e.printStackTrace();
        }
    }
}
