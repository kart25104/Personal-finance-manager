package com.binarybrains;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

public class SetBudget extends JFrame {
    private int userId;
    private JComboBox<String> categoryBox;
    private JTextField monthField, limitField;
    private JTable table;
    private DefaultTableModel model;

    public SetBudget(int userId) {
        this.userId = userId;
        setTitle("Set Budget");
        setSize(600, 450);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Month (YYYY-MM):"), gbc);
        monthField = new JTextField(LocalDate.now().toString().substring(0, 7));
        gbc.gridx = 1;
        formPanel.add(monthField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new JLabel("Category:"), gbc);
        categoryBox = new JComboBox<>(new String[]{
                "Food", "Rent", "Travel", "Shopping", "Entertainment", "Healthcare", "Other"
        });
        gbc.gridx = 1;
        formPanel.add(categoryBox, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(new JLabel("Limit Amount (₹):"), gbc);
        limitField = new JTextField();
        gbc.gridx = 1;
        formPanel.add(limitField, gbc);

        JButton saveBtn = new JButton("Save Budget");
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        formPanel.add(saveBtn, gbc);

        add(formPanel, BorderLayout.NORTH);

        String[] columns = {"Category", "Limit (₹)", "Spent (₹)", "Status"};
        model = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int col) { return false; }
        };
        table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JButton refreshBtn = new JButton("Refresh Status");
        add(refreshBtn, BorderLayout.SOUTH);

        saveBtn.addActionListener(e -> saveBudget());
        refreshBtn.addActionListener(e -> loadBudgetStatus());

        loadBudgetStatus();
        setVisible(true);
    }

    private void saveBudget() {
        try {
            String month = monthField.getText().trim();
            String category = (String) categoryBox.getSelectedItem();
            double limit = Double.parseDouble(limitField.getText().trim());

            if (BudgetDAO.setBudget(userId, month, category, limit)) {
                JOptionPane.showMessageDialog(this, "Budget saved!");
                loadBudgetStatus();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to save budget.");
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Enter a valid limit amount.");
        }
    }

    private void loadBudgetStatus() {
        model.setRowCount(0);
        String month = monthField.getText().trim();
        List<Object[]> list = BudgetDAO.getBudgetStatus(userId, month);
        for (Object[] row : list) {
            String category = (String) row[0];
            double limit = (double) row[1];
            double spent = (double) row[2];
            String status = spent > limit ? "⚠️ OVER BUDGET" : "OK";
            model.addRow(new Object[]{category, limit, spent, status});
        }
    }
}
