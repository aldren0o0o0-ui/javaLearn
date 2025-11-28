package com.example.javalearn.models;

import java.util.List;

public class Question {
    private int id;
    private String type;
    private String question;
    private List<String> choices;
    private String answer;
    private boolean answered = false;
    private String code;

    public int getId() {
        return id;
    }

    public String getType() {
        return type;
    }

    public String getQuestion() {
        return question;
    }

    public List<String> getChoices() {
        return choices;
    }

    public String getAnswer() {
        return answer;
    }

    public boolean isAnswered() { return answered; }

    public void setAnswered(boolean answered) { this.answered = answered; }

    public String getCode() { return code; }
}
