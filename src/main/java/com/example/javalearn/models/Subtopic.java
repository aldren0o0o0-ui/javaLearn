package com.example.javalearn.models;

import java.util.List;

public class Subtopic {
    private String title;
    private String description;
    private String code;
    private String syntax;
    private String explanation;
    private List<Point> points;
    private boolean completed = false;

    public Subtopic() {}

    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getCode() { return code; }
    public String getSyntax() { return syntax; }
    public List<Point> getPoints() { return points; }
    public String getExplanation() { return explanation; }

    public void setTitle(String title) { this.title = title; }
    public void setDescription(String description) { this.description = description; }
    public void setCode(String code) { this.code = code; }
    public void setPoints(List<Point> points) { this.points = points; }
    public void setExplanation(String explanation){ this.explanation = explanation; }

    public boolean isCompleted() { return completed; }
    public void setCompleted(boolean completed ) { this.completed = completed; }

}
