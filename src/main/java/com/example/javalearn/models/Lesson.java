package com.example.javalearn.models;

import java.util.List;

public class Lesson {
    private int id;
    private String title;
    private String description;
    private String time;
    private String level;
    private List<Subtopic> subtopics;
    private List<Point> points;

    private Section section;

    public Section getSection() {
        return section;
    }
    public void setSection(Section section) { this.section = section; }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription(){ return description; }
    public void setDescription(String description) { this.description = description; }

    public String getTime(){ return time; }
    public void setTime(String time){ this.time = time; }

    public String getLevel() { return level; }

    public List<Subtopic> getSubtopics() { return subtopics; }
    public void setSubtopics(List<Subtopic> subtopics) { this.subtopics = subtopics; }

    public List<Point> getPoints() { return points; }
    public void setPoints(List<Point> points) { this.points = points; }
}
