package com.binarybrains;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TransactionDAO {

    // Add new transaction
    public static boolean addTransaction(int userId, String date, String type,
                                         String category, double amount, String note) {
        String sql = "INSERT INTO transactions (user_id, date, type, category, amount, note) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, date);
            ps.setString(3, type);
            ps.setString(4, category);
            ps.setDouble(5, amount);
            ps.setString(6, note);
            ps.executeUpdate();
            return true;
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
            return false;
        }
    }

    // Get all transactions for a user
    public static List<Object[]> getTransactions(int userId) {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT transaction_id, date, type, category, amount, note FROM transactions WHERE user_id = ? ORDER BY date DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new Object[]{
                        rs.getInt("transaction_id"),
                        rs.getString("date"),
                        rs.getString("type"),
                        rs.getString("category"),
                        rs.getDouble("amount"),
                        rs.getString("note")
                });
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
        return list;
    }

    // Delete transaction
    public static boolean deleteTransaction(int transactionId) {
        String sql = "DELETE FROM transactions WHERE transaction_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, transactionId);
            ps.executeUpdate();
            return true;
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
            return false;
        }
    }

    // Get total income
    public static double getTotalIncome(int userId) {
        String sql = "SELECT SUM(amount) FROM transactions WHERE user_id = ? AND type = 'Income'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getDouble(1);
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
        return 0;
    }

    // Get total expense
    public static double getTotalExpense(int userId) {
        String sql = "SELECT SUM(amount) FROM transactions WHERE user_id = ? AND type = 'Expense'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getDouble(1);
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
        return 0;
    }
    // Category-wise expense totals (for pie chart)
    public static java.util.Map<String, Double> getCategoryExpenseTotals(int userId) {
        java.util.Map<String, Double> map = new java.util.LinkedHashMap<>();
        String sql = "SELECT category, SUM(amount) AS total FROM transactions " +
                "WHERE user_id = ? AND type = 'Expense' GROUP BY category";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                map.put(rs.getString("category"), rs.getDouble("total"));
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
        return map;
    }

    // Monthly totals (for line chart): month -> [income, expense]
    public static java.util.Map<String, double[]> getMonthlyTotals(int userId) {
        java.util.Map<String, double[]> map = new java.util.LinkedHashMap<>();
        String sql = "SELECT DATE_FORMAT(date, '%Y-%m') AS month, type, SUM(amount) AS total " +
                "FROM transactions WHERE user_id = ? GROUP BY month, type ORDER BY month";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                String month = rs.getString("month");
                String type = rs.getString("type");
                double total = rs.getDouble("total");
                map.putIfAbsent(month, new double[2]);
                if (type.equals("Income")) map.get(month)[0] = total;
                else map.get(month)[1] = total;
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
        return map;
    }
    public static boolean exportToCSV(int userId, String filePath) {
        String sql = "SELECT transaction_id, date, type, category, amount, note FROM transactions WHERE user_id = ? ORDER BY date";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             java.io.PrintWriter writer = new java.io.PrintWriter(new java.io.FileWriter(filePath))) {

            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();

            writer.println("ID,Date,Type,Category,Amount,Note");
            while (rs.next()) {
                writer.println(
                        rs.getInt("transaction_id") + "," +
                                rs.getString("date") + "," +
                                rs.getString("type") + "," +
                                rs.getString("category") + "," +
                                rs.getDouble("amount") + "," +
                                "\"" + rs.getString("note") + "\""
                );
            }
            return true;
        } catch (Exception e) {
            System.out.println("Export failed: " + e.getMessage());
            return false;
        }
    }
    public static boolean exportToPDF(int userId, String filePath) {
        String sql = "SELECT transaction_id, date, type, category, amount, note FROM transactions WHERE user_id = ? ORDER BY date";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();

            com.itextpdf.text.Document document = new com.itextpdf.text.Document();
            com.itextpdf.text.pdf.PdfWriter.getInstance(document, new java.io.FileOutputStream(filePath));
            document.open();

            // Title
            com.itextpdf.text.Font titleFont = new com.itextpdf.text.Font(
                    com.itextpdf.text.Font.FontFamily.HELVETICA, 18,
                    com.itextpdf.text.Font.BOLD, com.itextpdf.text.BaseColor.DARK_GRAY);
            com.itextpdf.text.Paragraph title = new com.itextpdf.text.Paragraph("Transaction Report", titleFont);
            title.setAlignment(com.itextpdf.text.Element.ALIGN_CENTER);
            title.setSpacingAfter(10);
            document.add(title);

            // Date generated
            com.itextpdf.text.Font subFont = new com.itextpdf.text.Font(
                    com.itextpdf.text.Font.FontFamily.HELVETICA, 10,
                    com.itextpdf.text.Font.ITALIC, com.itextpdf.text.BaseColor.GRAY);
            com.itextpdf.text.Paragraph sub = new com.itextpdf.text.Paragraph(
                    "Generated: " + new java.text.SimpleDateFormat("dd MMM yyyy HH:mm").format(new java.util.Date()), subFont);
            sub.setAlignment(com.itextpdf.text.Element.ALIGN_CENTER);
            sub.setSpacingAfter(20);
            document.add(sub);

            // Table — 6 columns
            com.itextpdf.text.pdf.PdfPTable table = new com.itextpdf.text.pdf.PdfPTable(6);
            table.setWidthPercentage(100);
            table.setWidths(new float[]{1f, 2f, 1.5f, 2f, 1.5f, 3f});

            // Header row
            com.itextpdf.text.Font headerFont = new com.itextpdf.text.Font(
                    com.itextpdf.text.Font.FontFamily.HELVETICA, 11,
                    com.itextpdf.text.Font.BOLD, com.itextpdf.text.BaseColor.WHITE);
            String[] headers = {"ID", "Date", "Type", "Category", "Amount", "Note"};
            for (String h : headers) {
                com.itextpdf.text.pdf.PdfPCell cell = new com.itextpdf.text.pdf.PdfPCell(
                        new com.itextpdf.text.Phrase(h, headerFont));
                cell.setBackgroundColor(new com.itextpdf.text.BaseColor(52, 58, 64));
                cell.setPadding(8);
                cell.setHorizontalAlignment(com.itextpdf.text.Element.ALIGN_CENTER);
                table.addCell(cell);
            }

            // Data rows
            com.itextpdf.text.Font cellFont = new com.itextpdf.text.Font(
                    com.itextpdf.text.Font.FontFamily.HELVETICA, 10);
            boolean alternate = false;
            while (rs.next()) {
                com.itextpdf.text.BaseColor rowColor = alternate
                        ? new com.itextpdf.text.BaseColor(245, 245, 245)
                        : com.itextpdf.text.BaseColor.WHITE;
                String[] values = {
                        String.valueOf(rs.getInt("transaction_id")),
                        rs.getString("date"),
                        rs.getString("type"),
                        rs.getString("category"),
                        String.format("%.2f", rs.getDouble("amount")),
                        rs.getString("note") != null ? rs.getString("note") : ""
                };
                for (String v : values) {
                    com.itextpdf.text.pdf.PdfPCell cell = new com.itextpdf.text.pdf.PdfPCell(
                            new com.itextpdf.text.Phrase(v, cellFont));
                    cell.setBackgroundColor(rowColor);
                    cell.setPadding(6);
                    table.addCell(cell);
                }
                alternate = !alternate;
            }

            document.add(table);
            document.close();
            return true;

        } catch (Exception e) {
            System.out.println("PDF Export failed: " + e.getMessage());
            return false;
        }
    }
    // Update existing transaction (Phase 7B)
    public static boolean updateTransaction(int transactionId, String date, String type,
                                            String category, double amount, String note) {
        String sql = "UPDATE transactions SET date=?, type=?, category=?, amount=?, note=? WHERE transaction_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, date);
            ps.setString(2, type);
            ps.setString(3, category);
            ps.setDouble(4, amount);
            ps.setString(5, note);
            ps.setInt(6, transactionId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            System.out.println("Update failed: " + e.getMessage());
            return false;
        }
    }

}