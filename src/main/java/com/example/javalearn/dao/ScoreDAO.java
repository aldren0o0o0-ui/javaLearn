package com.example.javalearn.dao;

import com.example.javalearn.database.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ScoreDAO {

    public boolean saveScore(int userId, String quizTitle, int score, int totalQuestions) {
        String sql = "INSERT INTO user_scores (user_id, quiz_title, score, total_questions) VALUES (?, ?, ?, ?) ON DUPLICATE KEY UPDATE score = VALUES(score), total_questions = VALUES(total_questions);";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            stmt.setString(2, quizTitle);
            stmt.setInt(3, score);
            stmt.setInt(4, totalQuestions);

            stmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    public Integer getUserScore(int userId, String quizTitle) {
        String sql = "SELECT score FROM user_scores WHERE user_id = ? AND quiz_title = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            stmt.setString(2, quizTitle);

            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("score");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null; // No previous score
    }


}
