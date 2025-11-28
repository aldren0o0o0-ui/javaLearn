package com.example.javalearn.models;

public class Problem {
    private final String title;
    private final String statement;
    private final String difficulty;
    private final String solutionCode;
    private final String solutionOutput;

    public Problem(String title, String statement, String difficulty, String solutionCode, String solutionOutput) {
        this.title = title;
        this.statement = statement;
        this.difficulty = difficulty;
        this.solutionCode = solutionCode;
        this.solutionOutput = solutionOutput;
    }

    public String getTitle() { return title;}
    public String getStatement() { return statement; }
    public String getDifficulty() { return difficulty; }
    public String getSolutionCode() { return solutionCode; }
    public String getSolutionOutput() { return solutionOutput; }

    @Override
    public String toString() {
        return title;
    } /// shown in ComboBox
}
