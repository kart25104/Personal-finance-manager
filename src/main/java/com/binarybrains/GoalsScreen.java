package com.binarybrains;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class GoalsScreen extends JFrame {

    private int userId;
    private JTextField nameField;
    private JTextField targetField;
    private JTextField deadlineField;
    private JTable table;
    private DefaultTableModel model;

    public GoalsScreen(int userId) {

        this.userId = userId;

        setTitle("Financial Goals");
        setSize(700, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        // Form Panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        // Goal Name
        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(new JLabel("Goal Name:"), gbc);

        nameField = new JTextField(20);
        gbc.gridx = 1;
        formPanel.add(nameField, gbc);

        // Target Amount
        gbc.gridx = 0;
        gbc.gridy = 1;
        formPanel.add(new JLabel("Target Amount (₹):"), gbc);

        targetField = new JTextField(20);
        gbc.gridx = 1;
        formPanel.add(targetField, gbc);

        // Deadline
        gbc.gridx = 0;
        gbc.gridy = 2;
        formPanel.add(new JLabel("Deadline (YYYY-MM-DD):"), gbc);

        deadlineField = new JTextField(20);
        gbc.gridx = 1;
        formPanel.add(deadlineField, gbc);

        // Add Goal Button
        JButton addBtn = new JButton("Add Goal");

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;

        formPanel.add(addBtn, gbc);

        add(formPanel, BorderLayout.NORTH);

        // Table
        String[] columns = {
                "ID",
                "Name",
                "Target (₹)",
                "Saved (₹)",
                "Deadline"
        };

        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };

        table = new JTable(model);
        table.setRowHeight(25);

        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);

        // Button Action
        addBtn.addActionListener(e -> addGoal());

        loadGoals();

        setVisible(true);
    }

    private void addGoal() {

        try {

            String name = nameField.getText().trim();

            double target =
                    Double.parseDouble(targetField.getText().trim());

            String deadline =
                    deadlineField.getText().trim();

            if (GoalDAO.addGoal(userId, name, target, deadline)) {

                JOptionPane.showMessageDialog(
                        this,
                        "Goal added successfully!"
                );

                nameField.setText("");
                targetField.setText("");
                deadlineField.setText("");

                loadGoals();
            }

        } catch (NumberFormatException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please enter a valid target amount."
            );
        }
    }

    private void loadGoals() {

        model.setRowCount(0);

        List<Object[]> list =
                GoalDAO.getGoals(userId);

        for (Object[] row : list) {
            model.addRow(row);
        }
    }
}