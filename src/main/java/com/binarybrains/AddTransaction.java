package com.binarybrains;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;

public class AddTransaction extends JFrame {

    // ── Fields ────────────────────────────────────────────────────────────────
    private int userId;
    private JComboBox<String> typeBox, categoryBox;
    private JTextField amountField, noteField, dateField;
    private JButton saveBtn, cancelBtn;

    // ── Edit mode fields ──────────────────────────────────────────────────────
    private int editTransactionId = -1;
    private boolean isEditMode = false;

    // ── Constructor (Add mode) ────────────────────────────────────────────────
    public AddTransaction(int userId) {
        this.userId = userId;

        setTitle("Add Transaction");
        setSize(400, 370);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new GridBagLayout());
        getContentPane().setBackground(new Color(245, 245, 245));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Title
        JLabel title = new JLabel("Add New Transaction", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 16));
        title.setForeground(new Color(33, 97, 140));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        add(title, gbc);

        gbc.gridwidth = 1;

        // Type
        gbc.gridx = 0; gbc.gridy = 1;
        add(new JLabel("Type:"), gbc);
        typeBox = new JComboBox<>(new String[]{"Income", "Expense"});
        gbc.gridx = 1;
        add(typeBox, gbc);

        // Category
        gbc.gridx = 0; gbc.gridy = 2;
        add(new JLabel("Category:"), gbc);
        categoryBox = new JComboBox<>(new String[]{
                "Salary", "Food", "Rent", "Travel",
                "Shopping", "Entertainment", "Healthcare", "Other"
        });
        gbc.gridx = 1;
        add(categoryBox, gbc);

        // Amount
        gbc.gridx = 0; gbc.gridy = 3;
        add(new JLabel("Amount (₹):"), gbc);
        amountField = new JTextField();
        gbc.gridx = 1;
        add(amountField, gbc);

        // Date
        gbc.gridx = 0; gbc.gridy = 4;
        add(new JLabel("Date (YYYY-MM-DD):"), gbc);
        dateField = new JTextField(LocalDate.now().toString());
        gbc.gridx = 1;
        add(dateField, gbc);

        // Note
        gbc.gridx = 0; gbc.gridy = 5;
        add(new JLabel("Note:"), gbc);
        noteField = new JTextField();
        gbc.gridx = 1;
        add(noteField, gbc);

        // Buttons
        saveBtn = new JButton("Save");
        saveBtn.setBackground(new Color(33, 97, 140));
        saveBtn.setForeground(Color.WHITE);
        saveBtn.setFont(new Font("Arial", Font.BOLD, 13));
        gbc.gridx = 0; gbc.gridy = 6;
        add(saveBtn, gbc);

        cancelBtn = new JButton("Cancel");
        cancelBtn.setBackground(new Color(200, 200, 200));
        cancelBtn.setFont(new Font("Arial", Font.BOLD, 13));
        gbc.gridx = 1;
        add(cancelBtn, gbc);

        // Actions
        saveBtn.addActionListener(e -> saveTransaction());
        cancelBtn.addActionListener(e -> dispose());
        setVisible(true);
    }

    // ── Constructor (Edit mode) ───────────────────────────────────────────────
    public AddTransaction(int userId, int transactionId, String date, String type,
                          String category, double amount, String note) {
        this(userId); // builds full UI first

        // Switch to edit mode
        this.editTransactionId = transactionId;
        this.isEditMode = true;

        // Pre-fill all fields with existing data
        dateField.setText(date);
        typeBox.setSelectedItem(type);
        categoryBox.setSelectedItem(category);
        amountField.setText(String.valueOf(amount));
        noteField.setText(note != null ? note : "");

        // Update title and button label
        setTitle("Edit Transaction");
        // Update the title label inside the form
        for (Component c : getContentPane().getComponents()) {
            if (c instanceof JLabel && ((JLabel) c).getText().equals("Add New Transaction")) {
                ((JLabel) c).setText("Edit Transaction");
                break;
            }
        }
        saveBtn.setText("Update");
    }

    // ── Save or Update ────────────────────────────────────────────────────────
    private void saveTransaction() {
        try {
            String type     = (String) typeBox.getSelectedItem();
            String category = (String) categoryBox.getSelectedItem();
            double amount   = Double.parseDouble(amountField.getText().trim());
            String date     = dateField.getText().trim();
            String note     = noteField.getText().trim();

            if (date.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Date cannot be empty!");
                return;
            }

            boolean success;

            if (isEditMode) {
                // ── Edit mode: update existing row ────────────────────────────
                success = TransactionDAO.updateTransaction(
                        editTransactionId, date, type, category, amount, note);
                if (success)
                    JOptionPane.showMessageDialog(this, "Transaction updated successfully!");
                else
                    JOptionPane.showMessageDialog(this, "Failed to update transaction!");
            } else {
                // ── Add mode: insert new row ──────────────────────────────────
                success = TransactionDAO.addTransaction(
                        userId, date, type, category, amount, note);
                if (success)
                    JOptionPane.showMessageDialog(this, "Transaction saved successfully!");
                else
                    JOptionPane.showMessageDialog(this, "Failed to save transaction!");
            }

            if (success) dispose();

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter a valid amount!");
        }
    }
}