package com.binarybrains;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class GoalDAO {

    public static boolean addGoal(int userId, String name, double target, String deadline) {
        String sql = "INSERT INTO goals (user_id, name, target_amount, saved_amount, deadline) VALUES (?, ?, ?, 0, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, name);
            ps.setDouble(3, target);
            ps.setString(4, deadline);
            ps.executeUpdate();
            return true;
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
            return false;
        }
    }

    public static List<Object[]> getGoals(int userId) {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT goal_id, name, target_amount, saved_amount, deadline FROM goals WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new Object[]{
                        rs.getInt("goal_id"), rs.getString("name"),
                        rs.getDouble("target_amount"), rs.getDouble("saved_amount"),
                        rs.getString("deadline")
                });
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
        return list;
    }

    public static boolean updateSavedAmount(int goalId, double newSavedAmount) {
        String sql = "UPDATE goals SET saved_amount = ? WHERE goal_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, newSavedAmount);
            ps.setInt(2, goalId);
            ps.executeUpdate();
            return true;
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
            return false;
        }
    }

    public static boolean deleteGoal(int goalId) {
        String sql = "DELETE FROM goals WHERE goal_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, goalId);
            ps.executeUpdate();
            return true;
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
            return false;
        }
    }
}