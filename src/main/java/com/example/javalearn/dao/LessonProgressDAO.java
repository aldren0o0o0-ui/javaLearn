package com.example.javalearn.dao;

import com.example.javalearn.database.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class LessonProgressDAO {

    /// Mark lesson as a completed
    public static void markLessonCompleted(int userId, int lessonId){
        String sql = "INSERT IGNORE INTO lesson_completion(user_id, lesson_id) VALUES (?,?)";
        try(Connection conn = DBConnection.getConnection()){
            PreparedStatement stmt = conn.prepareStatement(sql);

            stmt.setInt(1, userId);
            stmt.setInt(2, lessonId);
            stmt.executeUpdate();
        } catch (Exception e){
            e.printStackTrace();
        }
    }
    public static int getCompetedLessonsCount(int userId){
        String sql = "SELECT COUNT(*) FROM lesson_completion WHERE user_id=?";
        try(Connection conn = DBConnection.getConnection()) {
            PreparedStatement stmt = conn.prepareStatement(sql);

            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (Exception e ){
            e.printStackTrace();
        }
        return 0;
    }

    public static void markSubtopicVisited(int userId, int lessonId, int subtopicIndex){
        String sql = "INSERT IGNORE INTO subtopic_progress(user_id, lesson_id, subtopic_index) VALUES (?,?,?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            stmt.setInt(2, lessonId);
            stmt.setInt(3, subtopicIndex);
            stmt.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    // Count total visited subtopics for a lesson
    public static int getVisitedSubtopics(int userId, int lessonId) {
        String sql = "SELECT COUNT(*) FROM subtopic_progress WHERE user_id=? AND lesson_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            stmt.setInt(2, lessonId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) return rs.getInt(1);

        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    // Save resume position
    public static void saveResumePoint(int userId, int lessonId, int index) {
        String sql = """
                INSERT INTO lesson_resume(user_id, lesson_id, last_subtopic_index)
                VALUES (?,?,?)
                ON DUPLICATE KEY UPDATE last_subtopic_index = VALUES(last_subtopic_index)
                """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            stmt.setInt(2, lessonId);
            stmt.setInt(3, index);
            stmt.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Load resume position
    public static int getResumePoint(int userId, int lessonId) {
        String sql = "SELECT last_subtopic_index FROM lesson_resume WHERE user_id=? AND lesson_id=?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            stmt.setInt(2, lessonId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) return rs.getInt(1);

        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;  // Start at beginning if no progress
    }
}
