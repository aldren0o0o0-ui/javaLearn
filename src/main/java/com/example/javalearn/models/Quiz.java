package com.example.javalearn.models;

import java.util.List;

public class Quiz {
    private int id;
    private String title;
    private String description;
    private List<Question> questions;

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public List<Question> getQuestions() {
        return questions;
    }
}
