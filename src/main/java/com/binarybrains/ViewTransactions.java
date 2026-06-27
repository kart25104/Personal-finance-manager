package com.binarybrains;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ViewTransactions extends JFrame {

    // ── Fields ────────────────────────────────────────────────────────────────
    private int userId;
    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private JButton deleteBtn, refreshBtn, closeBtn;

    // ── Constructor ───────────────────────────────────────────────────────────
    public ViewTransactions(int userId) {
        this.userId = userId;

        setTitle("All Transactions");
        setSize(800, 520);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(new Color(245, 245, 245));

        // ── TOP PANEL: Title + Search ─────────────────────────────────────────
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(245, 245, 245));

        // Title
        JLabel titleLabel = new JLabel("Transaction History", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titleLabel.setForeground(new Color(33, 97, 140));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 6, 0));
        topPanel.add(titleLabel, BorderLayout.NORTH);

        // Search bar
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.setBackground(new Color(248, 249, 250));
        searchPanel.add(new JLabel("  Search:"));

        searchField = new JTextField(22);
        searchField.setFont(new Font("Arial", Font.PLAIN, 13));
        searchPanel.add(searchField);

        JButton searchBtn = new JButton("Filter");
        searchBtn.setBackground(new Color(0, 123, 255));
        searchBtn.setForeground(Color.WHITE);
        searchBtn.setFont(new Font("Arial", Font.BOLD, 12));
        searchPanel.add(searchBtn);

        JButton clearBtn = new JButton("Clear");
        clearBtn.setFont(new Font("Arial", Font.BOLD, 12));
        searchPanel.add(clearBtn);

        topPanel.add(searchPanel, BorderLayout.SOUTH);

        add(topPanel, BorderLayout.NORTH);

        // ── TABLE ─────────────────────────────────────────────────────────────
        tableModel = new DefaultTableModel(
                new String[]{"ID", "Date", "Type", "Category", "Amount", "Note"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        table = new JTable(tableModel);
        table.setRowHeight(26);
        table.setFont(new Font("Arial", Font.PLAIN, 13));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        table.getTableHeader().setBackground(new Color(33, 97, 140));
        table.getTableHeader().setForeground(Color.WHITE);

        add(new JScrollPane(table), BorderLayout.CENTER);

        // ── BUTTON PANEL ──────────────────────────────────────────────────────
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 10));
        btnPanel.setBackground(new Color(245, 245, 245));

        // Delete
        deleteBtn = new JButton("Delete Selected");
        deleteBtn.setBackground(new Color(220, 53, 69));
        deleteBtn.setForeground(Color.WHITE);
        deleteBtn.setFont(new Font("Arial", Font.BOLD, 13));
        btnPanel.add(deleteBtn);

        // Refresh
        refreshBtn = new JButton("Refresh");
        refreshBtn.setBackground(new Color(33, 97, 140));
        refreshBtn.setForeground(Color.WHITE);
        refreshBtn.setFont(new Font("Arial", Font.BOLD, 13));
        btnPanel.add(refreshBtn);

        // Edit Selected
        JButton editBtn = new JButton("Edit Selected");
        editBtn.setBackground(new Color(255, 193, 7));
        editBtn.setForeground(Color.BLACK);
        editBtn.setFont(new Font("Arial", Font.BOLD, 13));
        btnPanel.add(editBtn);

        // Export CSV
        JButton exportCsvBtn = new JButton("Export CSV");
        exportCsvBtn.setBackground(new Color(40, 167, 69));
        exportCsvBtn.setForeground(Color.WHITE);
        exportCsvBtn.setFont(new Font("Arial", Font.BOLD, 13));
        btnPanel.add(exportCsvBtn);

        // Export PDF
        JButton exportPdfBtn = new JButton("Export PDF");
        exportPdfBtn.setBackground(new Color(108, 117, 125));
        exportPdfBtn.setForeground(Color.WHITE);
        exportPdfBtn.setFont(new Font("Arial", Font.BOLD, 13));
        btnPanel.add(exportPdfBtn);

        // Close
        closeBtn = new JButton("Close");
        closeBtn.setFont(new Font("Arial", Font.BOLD, 13));
        btnPanel.add(closeBtn);

        add(btnPanel, BorderLayout.SOUTH);

        // ── LOAD DATA ─────────────────────────────────────────────────────────
        loadTransactions("");

        // ── ACTION LISTENERS ──────────────────────────────────────────────────

        // Search / Filter
        searchBtn.addActionListener(e -> loadTransactions(searchField.getText()));
        clearBtn.addActionListener(e -> {
            searchField.setText("");
            loadTransactions("");
        });
        searchField.addActionListener(e -> loadTransactions(searchField.getText()));

        // Delete
        deleteBtn.addActionListener(e -> deleteSelected());

        // Refresh
        refreshBtn.addActionListener(e -> loadTransactions(searchField.getText()));

        // Edit Selected
        editBtn.addActionListener(e -> {
            int selectedRow = table.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "Please select a transaction to edit.");
                return;
            }
            int transactionId = (int) tableModel.getValueAt(selectedRow, 0);
            String date       = (String) tableModel.getValueAt(selectedRow, 1);
            String type       = (String) tableModel.getValueAt(selectedRow, 2);
            String category   = (String) tableModel.getValueAt(selectedRow, 3);
            double amount     = (double) tableModel.getValueAt(selectedRow, 4);
            String note       = tableModel.getValueAt(selectedRow, 5) != null
                    ? (String) tableModel.getValueAt(selectedRow, 5) : "";

            AddTransaction editWindow = new AddTransaction(
                    userId, transactionId, date, type, category, amount, note);
            editWindow.setVisible(true);
            editWindow.addWindowListener(new java.awt.event.WindowAdapter() {
                @Override
                public void windowClosed(java.awt.event.WindowEvent we) {
                    loadTransactions(searchField.getText());
                }
            });
        });

        // Export CSV
        exportCsvBtn.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            chooser.setSelectedFile(new java.io.File("transactions.csv"));
            if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                String path = chooser.getSelectedFile().getAbsolutePath();
                if (!path.endsWith(".csv")) path += ".csv";
                if (TransactionDAO.exportToCSV(userId, path))
                    JOptionPane.showMessageDialog(this, "CSV exported to:\n" + path);
                else
                    JOptionPane.showMessageDialog(this, "CSV export failed.");
            }
        });

        // Export PDF
        exportPdfBtn.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            chooser.setSelectedFile(new java.io.File("transactions.pdf"));
            if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                String path = chooser.getSelectedFile().getAbsolutePath();
                if (!path.endsWith(".pdf")) path += ".pdf";
                if (TransactionDAO.exportToPDF(userId, path))
                    JOptionPane.showMessageDialog(this, "PDF exported to:\n" + path);
                else
                    JOptionPane.showMessageDialog(this, "PDF export failed.");
            }
        });

        // Close
        closeBtn.addActionListener(e -> dispose());

        setVisible(true);
    }

    // ── loadTransactions (with search/filter support) ─────────────────────────
    private void loadTransactions(String keyword) {
        tableModel.setRowCount(0);
        List<Object[]> list = TransactionDAO.getTransactions(userId);
        String kw = keyword.toLowerCase().trim();
        for (Object[] row : list) {
            // row: [0]=ID, [1]=date, [2]=type, [3]=category, [4]=amount, [5]=note
            if (kw.isEmpty()
                    || String.valueOf(row[1]).toLowerCase().contains(kw)   // date
                    || String.valueOf(row[2]).toLowerCase().contains(kw)   // type
                    || String.valueOf(row[3]).toLowerCase().contains(kw)   // category
                    || (row[5] != null && String.valueOf(row[5]).toLowerCase().contains(kw))) { // note
                tableModel.addRow(row);
            }
        }
    }

    // ── deleteSelected ────────────────────────────────────────────────────────
    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a transaction to delete!");
            return;
        }
        int id = (int) tableModel.getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(this, "Delete this transaction?");
        if (confirm == JOptionPane.YES_OPTION) {
            if (TransactionDAO.deleteTransaction(id)) {
                JOptionPane.showMessageDialog(this, "Deleted successfully!");
                loadTransactions(searchField.getText());
            }
        }
    }
}