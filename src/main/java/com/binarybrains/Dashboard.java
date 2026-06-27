package com.binarybrains;

import javax.swing.*;
import java.awt.*;

public class Dashboard extends JFrame {

    private int userId;

    private JLabel balanceLabel;
    private JLabel incomeLabel;
    private JLabel expenseLabel;

    public Dashboard(int userId) {

        this.userId = userId;

        setTitle("Personal Finance Manager");
        setSize(600, 450);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel panel = new JPanel();
        panel.setLayout(null);
        add(panel);

        JLabel title = new JLabel("Dashboard");
        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setBounds(220, 20, 200, 30);
        panel.add(title);

        JLabel balanceText = new JLabel("Balance:");
        balanceText.setBounds(60, 80, 100, 30);
        panel.add(balanceText);

        balanceLabel = new JLabel("₹0.00");
        balanceLabel.setBounds(180, 80, 200, 30);
        panel.add(balanceLabel);

        JLabel incomeText = new JLabel("Income:");
        incomeText.setBounds(60, 120, 100, 30);
        panel.add(incomeText);

        incomeLabel = new JLabel("₹0.00");
        incomeLabel.setBounds(180, 120, 200, 30);
        panel.add(incomeLabel);

        JLabel expenseText = new JLabel("Expense:");
        expenseText.setBounds(60, 160, 100, 30);
        panel.add(expenseText);

        expenseLabel = new JLabel("₹0.00");
        expenseLabel.setBounds(180, 160, 200, 30);
        panel.add(expenseLabel);

        JButton addTransactionBtn = new JButton("Add Transaction");
        addTransactionBtn.setBounds(60, 220, 180, 40);
        panel.add(addTransactionBtn);

        JButton viewTransactionsBtn = new JButton("View Transactions");
        viewTransactionsBtn.setBounds(320, 220, 180, 40);
        panel.add(viewTransactionsBtn);

        JButton setBudgetBtn = new JButton("Set Budget");
        setBudgetBtn.setBounds(60, 270, 180, 40);
        panel.add(setBudgetBtn);

        setBudgetBtn.addActionListener(e -> new SetBudget(userId));

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setBounds(190, 370, 180, 40);
        panel.add(logoutBtn);

        JButton reportsBtn = new JButton("Reports");
        reportsBtn.setBounds(320, 270, 180, 40);
        panel.add(reportsBtn);


        JButton goalsBtn = new JButton("Goals");
        goalsBtn.setBounds(190, 320, 180, 40);
        panel.add(goalsBtn);

        goalsBtn.addActionListener(e -> new GoalsScreen(userId));



        reportsBtn.addActionListener(e -> new Reports(userId));

        addTransactionBtn.addActionListener(e -> {
            AddTransaction at = new AddTransaction(userId);
            at.addWindowListener(new java.awt.event.WindowAdapter() {
                public void windowClosed(java.awt.event.WindowEvent e) {
                    updateSummary();
                }
            });
        });

        viewTransactionsBtn.addActionListener(e -> new ViewTransactions(userId));

        logoutBtn.addActionListener(e -> {
            dispose();
            new LoginScreen();
        });

        updateSummary();

        setVisible(true);
    }

    private void updateSummary() {

        double income = TransactionDAO.getTotalIncome(userId);
        double expense = TransactionDAO.getTotalExpense(userId);
        double balance = income - expense;

        balanceLabel.setText("₹ " + String.format("%.2f", balance));
        incomeLabel.setText("₹ " + String.format("%.2f", income));
        expenseLabel.setText("₹ " + String.format("%.2f", expense));
    }
}