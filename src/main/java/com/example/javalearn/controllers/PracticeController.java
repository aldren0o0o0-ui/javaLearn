package com.example.javalearn.controllers;

import com.example.javalearn.models.PracticeProblem;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;

import java.io.InputStreamReader;
import java.lang.reflect.Type;
import java.util.List;
import java.util.Map;

public class PracticeController {
    @FXML
    private ComboBox<String> levelDropdown;
    @FXML
    private ComboBox<String> problemDropdown;
    @FXML
    private TextArea displayArea;
    @FXML
    private Button btnCodeEditor, btnSolution;

    private Map<String, List<PracticeProblem>> problemsMap;
    private PracticeProblem currentProblem;

    @FXML
    public void initialize() {
        loadData();

        levelDropdown.setOnAction(e -> updateProblemDropdown());
        problemDropdown.setOnAction(e -> showProblemDescription());
        btnCodeEditor.setOnAction(e -> showCodeEditor());
        btnSolution.setOnAction(e -> showSolution());
    }

    private void loadData() {
        try (InputStreamReader reader = new InputStreamReader(
                getClass().getResourceAsStream("/data/problems.json")
        )) {
            Gson gson = new Gson();
            JsonObject jsonObject = gson.fromJson(reader, JsonObject.class);
            Type type = new TypeToken<Map<String, List<Map<String, Object>>>>() {
            }.getType();

            jsonObject.getAsJsonArray("levels").forEach(level -> {
                String levelName = level.getAsJsonObject().get("name").getAsString();
                List<PracticeProblem> problems = gson.fromJson(
                        level.getAsJsonObject().get("problems"),
                        new TypeToken<List<PracticeProblem>>() {
                        }.getType()
                );
                if (problemsMap == null) problemsMap = new java.util.HashMap<>();
                problemsMap.put(levelName, problems);
            });
            levelDropdown.getItems().addAll(problemsMap.keySet());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void updateProblemDropdown() {
        problemDropdown.getItems().clear();
        String selectedLevel = levelDropdown.getValue();
        if (selectedLevel != null && problemsMap.containsKey(selectedLevel)) {
            for (PracticeProblem p : problemsMap.get(selectedLevel)) {
                problemDropdown.getItems().add(p.getTitle());
            }
        }
    }

    private void showProblemDescription() {
        String level = levelDropdown.getValue();
        String title = problemDropdown.getValue();

        if (level == null || title == null) return;

        currentProblem = problemsMap.get(level).stream()
                .filter(p -> p.getTitle().equals(title))
                .findFirst().orElse(null);

        if (currentProblem != null) {
            displayArea.setText(currentProblem.getDescription());
        }
    }


    private void showCodeEditor() {
        displayArea.setEditable(true);
        displayArea.setText("// Type your code");
    }

    private void showSolution() {
        if (currentProblem != null) {
            displayArea.setEditable(false);
            displayArea.setText(currentProblem.getSolution());
        }

    }
}