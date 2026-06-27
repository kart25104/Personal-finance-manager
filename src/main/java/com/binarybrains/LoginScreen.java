package com.binarybrains;

import javax.swing.*;
import java.awt.*;

public class LoginScreen extends JFrame {

    JTextField usernameField;
    JPasswordField passwordField;
    JTextField emailField;

    public LoginScreen() {
        // Window settings
        setTitle("Finance Manager - Login");
        setSize(400, 330);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // center on screen
        setLayout(null);

        // Title Label
        JLabel title = new JLabel("Finance Manager");
        title.setBounds(80, 20, 250, 30);
        title.setFont(new Font("Arial", Font.BOLD, 16));
        add(title);
        // logo
        setIconImage(new ImageIcon("C:/Users/KARTIKA/FinanceManager/FinanceManager/src/main/_financial-management-logo-png-transparent-png.png").getImage());

        // Username
        JLabel userLabel = new JLabel("Username:");
        userLabel.setBounds(60, 80, 100, 25);
        add(userLabel);

        usernameField = new JTextField();
        usernameField.setBounds(160, 80, 180, 25);
        add(usernameField);

        // Password hai ye
        JLabel passLabel = new JLabel("Password:");
        passLabel.setBounds(60, 120, 100, 25);
        add(passLabel);

        passwordField = new JPasswordField();
        passwordField.setBounds(160, 120, 180, 25);
        add(passwordField);

        // Email ke liye hai
        JLabel emailLabel = new JLabel("Email:");
        emailLabel.setBounds(60, 160, 100, 25);
        add(emailLabel);

        emailField = new JTextField();
        emailField.setBounds(160, 160, 180, 25);
        add(emailField);

        // Login Button yaha hai
        JButton loginBtn = new JButton("Login");
        loginBtn.setBounds(100, 200, 100, 30);
        add(loginBtn);

        // Register Button ka code
        JButton registerBtn = new JButton("Register");
        registerBtn.setBounds(210, 200, 100, 30);
        add(registerBtn);

        // Forgot Password Button
        JButton forgotPasswordBtn = new JButton("Forgot Password?");
        forgotPasswordBtn.setBounds(130, 240, 150, 25);
        add(forgotPasswordBtn);

        // Login Button Action
        loginBtn.addActionListener(e -> {
            String username = usernameField.getText();
            String password = new String(passwordField.getPassword());

            UserDAO dao = new UserDAO();
            int userId = dao.loginUser(username, password);

            if (userId != -1) {
                JOptionPane.showMessageDialog(this, "✅ Login Successful!");
                dispose();
                new Dashboard(userId);
            } else {
                JOptionPane.showMessageDialog(this, "❌ Invalid username or password!");
            }
        });

        // Register Button Action
        registerBtn.addActionListener(e -> {
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword());
            String email = emailField.getText().trim();

            if (username.isEmpty() || password.isEmpty() || email.isEmpty()) {
                JOptionPane.showMessageDialog(this, "❌ Username, password, and email are all required!");
                return;
            }

            UserDAO dao = new UserDAO();
            boolean success = dao.registerUser(username, password, email);

            if (success) {
                JOptionPane.showMessageDialog(this, "✅ Registered Successfully! Please Login.");
            } else {
                JOptionPane.showMessageDialog(this, "❌ Registration failed. Username may already exist.");
            }
        });

        // Forgot Password Button Action
        forgotPasswordBtn.addActionListener(e -> new ForgotPassword());

        setVisible(true);
    }
}