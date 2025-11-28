package com.example.javalearn.data;

import com.example.javalearn.models.PracticeProblem;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.InputStreamReader;
import java.lang.reflect.Type;
import java.util.List;

public class PracticeData {
    public static List<PracticeProblem> loadProblems() {
        Gson gson = new Gson();
        Type listType = new TypeToken<List<PracticeProblem>>(){}.getType();

        try (InputStreamReader reader = new InputStreamReader(
                PracticeData.class.getResourceAsStream("/data/problems.json")
        )){
            return gson.fromJson(reader, listType);
        } catch (Exception e){
            e.printStackTrace();
            return List.of();
        }
    }
}
