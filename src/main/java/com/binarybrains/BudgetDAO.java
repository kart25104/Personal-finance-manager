package com.binarybrains;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BudgetDAO {

    public static boolean setBudget(int userId, String month, String category, double limitAmount) {
        String sql = "INSERT INTO budgets (user_id, month, category, limit_amount) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, month);
            ps.setString(3, category);
            ps.setDouble(4, limitAmount);
            ps.executeUpdate();
            return true;
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
            return false;
        }
    }

    // Returns list of [category, limit_amount, spent_amount]
    public static List<Object[]> getBudgetStatus(int userId, String month) {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT category, limit_amount FROM budgets WHERE user_id = ? AND month = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, month);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                String category = rs.getString("category");
                double limit = rs.getDouble("limit_amount");
                double spent = getSpentForCategory(userId, month, category);
                list.add(new Object[]{category, limit, spent});
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
        return list;
    }

    private static double getSpentForCategory(int userId, String month, String category) {
        String sql = "SELECT SUM(amount) FROM transactions WHERE user_id = ? AND type = 'Expense' " +
                "AND category = ? AND DATE_FORMAT(date, '%Y-%m') = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, category);
            ps.setString(3, month);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getDouble(1);
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
        return 0;
    }

    public static boolean deleteBudget(int budgetId) {
        String sql = "DELETE FROM budgets WHERE budget_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, budgetId);
            ps.executeUpdate();
            return true;
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
            return false;
        }
    }
}
