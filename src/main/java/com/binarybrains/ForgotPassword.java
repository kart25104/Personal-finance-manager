package com.binarybrains;

import javax.swing.*;
import java.awt.*;

public class ForgotPassword extends JFrame {

    private JTextField usernameField, emailField;
    private JPasswordField newPasswordField, confirmPasswordField;
    private JButton verifyBtn, resetBtn;
    private boolean verified = false;

    public ForgotPassword() {
        setTitle("Forgot Password");
        setSize(400, 320);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("Reset Your Password", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 16));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        add(title, gbc);
        gbc.gridwidth = 1;

        gbc.gridx = 0; gbc.gridy = 1;
        add(new JLabel("Username:"), gbc);
        usernameField = new JTextField();
        gbc.gridx = 1;
        add(usernameField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        add(new JLabel("Email:"), gbc);
        emailField = new JTextField();
        gbc.gridx = 1;
        add(emailField, gbc);

        verifyBtn = new JButton("Verify Identity");
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        add(verifyBtn, gbc);
        gbc.gridwidth = 1;

        // New password fields — hidden until verification succeeds
        gbc.gridx = 0; gbc.gridy = 4;
        JLabel newPassLabel = new JLabel("New Password:");
        add(newPassLabel, gbc);
        newPasswordField = new JPasswordField();
        gbc.gridx = 1;
        add(newPasswordField, gbc);

        gbc.gridx = 0; gbc.gridy = 5;
        JLabel confirmLabel = new JLabel("Confirm Password:");
        add(confirmLabel, gbc);
        confirmPasswordField = new JPasswordField();
        gbc.gridx = 1;
        add(confirmPasswordField, gbc);

        resetBtn = new JButton("Reset Password");
        gbc.gridx = 0; gbc.gridy = 6; gbc.gridwidth = 2;
        add(resetBtn, gbc);

        // Initially disable the new-password section until verified
        newPasswordField.setEnabled(false);
        confirmPasswordField.setEnabled(false);
        resetBtn.setEnabled(false);

        verifyBtn.addActionListener(e -> verifyIdentity());
        resetBtn.addActionListener(e -> resetPassword());

        setVisible(true);
    }

    private void verifyIdentity() {
        String username = usernameField.getText().trim();
        String email = emailField.getText().trim();

        if (username.isEmpty() || email.isEmpty()) {
            JOptionPane.showMessageDialog(this, "❌ Enter both username and email.");
            return;
        }

        UserDAO dao = new UserDAO();
        verified = dao.verifyUserForReset(username, email);

        if (verified) {
            JOptionPane.showMessageDialog(this, "✅ Identity verified! Enter your new password below.");
            newPasswordField.setEnabled(true);
            confirmPasswordField.setEnabled(true);
            resetBtn.setEnabled(true);
            usernameField.setEnabled(false);
            emailField.setEnabled(false);
            verifyBtn.setEnabled(false);
        } else {
            JOptionPane.showMessageDialog(this, "❌ Username and email do not match any account.");
        }
    }

    private void resetPassword() {
        if (!verified) {
            JOptionPane.showMessageDialog(this, "❌ Please verify your identity first.");
            return;
        }

        String newPassword = new String(newPasswordField.getPassword());
        String confirmPassword = new String(confirmPasswordField.getPassword());

        if (newPassword.isEmpty() || confirmPassword.isEmpty()) {
            JOptionPane.showMessageDialog(this, "❌ Please fill both password fields.");
            return;
        }

        if (!newPassword.equals(confirmPassword)) {
            JOptionPane.showMessageDialog(this, "❌ Passwords do not match.");
            return;
        }

        String username = usernameField.getText().trim();
        String email = emailField.getText().trim();

        UserDAO dao = new UserDAO();
        boolean success = dao.resetPassword(username, email, newPassword);

        if (success) {
            JOptionPane.showMessageDialog(this, "✅ Password reset successfully! Please login with your new password.");
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "❌ Failed to reset password. Try again.");
        }
    }
}