package com.example.javalearn.utils;

import com.example.javalearn.models.QuizSection;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.*;


public class QuizLoader {
    public static QuizSection loadQuizzes() {

        InputStream inputStream = QuizLoader.class.getResourceAsStream("/data/quiz.json");

        if (inputStream == null){
            System.err.println("quiz.json not found");
            return null;
        }

        try(Reader reader = new InputStreamReader(inputStream)) {
            Gson gson = new Gson();
            return gson.fromJson(reader, QuizSection.class);
        } catch (Exception e){
            e.printStackTrace();
            return null;
        }

    }
}
