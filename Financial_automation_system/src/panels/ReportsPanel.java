package panels;

import utilities.DBConnection;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;
import java.text.DecimalFormat;

public class ReportsPanel extends JFrame {
    private JTextArea txtReport;
    private JComboBox<String> cmbReportType;
    private JButton btnGenerate, btnPrint, btnExport, btnClose;

    public ReportsPanel() {
        setTitle("System Reports & Analytics");
        setSize(900, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Title
        JLabel titleLabel = new JLabel("Finance System Reports", JLabel.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setForeground(new Color(25, 25, 112));
        mainPanel.add(titleLabel, BorderLayout.NORTH);
        
        // Control Panel
        JPanel controlPanel = new JPanel(new FlowLayout());
        controlPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        
        controlPanel.add(new JLabel("Report Type:"));
        cmbReportType = new JComboBox<>(new String[]{
            "System Overview",
            "Account Summary", 
            "Transaction History",
            "Branch Performance",
            "Loan Portfolio",
            "Card Inventory",
            "Customer Statistics"
        });
        cmbReportType.setPreferredSize(new Dimension(200, 30));
        controlPanel.add(cmbReportType);
        
        btnGenerate = createButton("Generate Report", new Color(70, 130, 180));
        btnPrint = createButton("Print", new Color(46, 139, 87));
        btnExport = createButton("Export", new Color(147, 112, 219));
        btnClose = createButton("Close", new Color(178, 34, 34));
        
        controlPanel.add(btnGenerate);
        controlPanel.add(btnPrint);
        controlPanel.add(btnExport);
        controlPanel.add(btnClose);
        
        mainPanel.add(controlPanel, BorderLayout.NORTH);
        
        // Report Display Area
        txtReport = new JTextArea();
        txtReport.setFont(new Font("Consolas", Font.PLAIN, 12));
        txtReport.setEditable(false);
        txtReport.setBackground(new Color(245, 245, 245));
        
        JScrollPane scrollPane = new JScrollPane(txtReport);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Report Output"));
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        
        // Status Bar
        JLabel statusLabel = new JLabel(" Ready - Select a report type and click Generate");
        statusLabel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        statusLabel.setForeground(Color.GRAY);
        mainPanel.add(statusLabel, BorderLayout.SOUTH);
        
        add(mainPanel);
        
        // Action listeners
        btnGenerate.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                generateReport();
            }
        });
        
        btnPrint.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                JOptionPane.showMessageDialog(ReportsPanel.this, 
                    "Print functionality would be implemented here", 
                    "Print Report", JOptionPane.INFORMATION_MESSAGE);
            }
        });
        
        btnExport.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                JOptionPane.showMessageDialog(ReportsPanel.this, 
                    "Export functionality would be implemented here", 
                    "Export Report", JOptionPane.INFORMATION_MESSAGE);
            }
        });
        
        btnClose.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });
        
        // Generate default report on startup
        generateReport();
        setVisible(true);
    }
    
    private JButton createButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        return button;
    }
    
    private void generateReport() {
        String reportType = (String) cmbReportType.getSelectedItem();
        
        switch (reportType) {
            case "System Overview":
                generateSystemOverview();
                break;
            case "Account Summary":
                generateAccountSummary();
                break;
            case "Transaction History":
                generateTransactionHistory();
                break;
            case "Branch Performance":
                generateBranchPerformance();
                break;
            case "Loan Portfolio":
                generateLoanPortfolio();
                break;
            case "Card Inventory":
                generateCardInventory();
                break;
            case "Customer Statistics":
                generateCustomerStatistics();
                break;
        }
    }
    
    private void generateSystemOverview() {
        StringBuilder report = new StringBuilder();
        DecimalFormat df = new DecimalFormat("#,##0.00");
        
        report.append("FINANCE SYSTEM OVERVIEW REPORT\n");
        report.append("Generated on: ").append(new java.util.Date()).append("\n");
        report.append(repeatString("=", 80)).append("\n\n");
        
        try (Connection conn = DBConnection.getConnection()) {
            
            // Total Accounts
            String accountsSql = "SELECT COUNT(*) as total, SUM(Balance) as totalBalance, " +
                                "AVG(Balance) as avgBalance FROM Account WHERE Status = 'Active'";
            try (PreparedStatement stmt = conn.prepareStatement(accountsSql);
                 ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    report.append("ACCOUNTS SUMMARY:\n");
                    report.append("├─ Total Active Accounts: ").append(rs.getInt("total")).append("\n");
                    report.append("├─ Total Balance: $").append(df.format(rs.getDouble("totalBalance"))).append("\n");
                    report.append("└─ Average Balance: $").append(df.format(rs.getDouble("avgBalance"))).append("\n\n");
                }
            }
            
            // Account Types Distribution
            String typesSql = "SELECT AccountType, COUNT(*) as count, SUM(Balance) as balance " +
                             "FROM Account WHERE Status = 'Active' GROUP BY AccountType";
            try (PreparedStatement stmt = conn.prepareStatement(typesSql);
                 ResultSet rs = stmt.executeQuery()) {
                report.append("ACCOUNT TYPES DISTRIBUTION:\n");
                while (rs.next()) {
                    report.append("├─ ").append(rs.getString("AccountType")).append(": ")
                          .append(rs.getInt("count")).append(" accounts, $")
                          .append(df.format(rs.getDouble("balance"))).append("\n");
                }
                report.append("\n");
            }
            
            // Transactions Summary
            String transSql = "SELECT COUNT(*) as total, SUM(Amount) as totalAmount, " +
                             "AVG(Amount) as avgAmount FROM Transaction WHERE Status = 'Completed'";
            try (PreparedStatement stmt = conn.prepareStatement(transSql);
                 ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    report.append("TRANSACTIONS SUMMARY:\n");
                    report.append("├─ Total Completed Transactions: ").append(rs.getInt("total")).append("\n");
                    report.append("├─ Total Amount Processed: $").append(df.format(rs.getDouble("totalAmount"))).append("\n");
                    report.append("└─ Average Transaction: $").append(df.format(rs.getDouble("avgAmount"))).append("\n\n");
                }
            }
            
            // Loans Summary
            String loansSql = "SELECT COUNT(*) as total, SUM(Amount) as totalAmount, " +
                             "AVG(Amount) as avgAmount FROM Loan WHERE Status = 'Active'";
            try (PreparedStatement stmt = conn.prepareStatement(loansSql);
                 ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    report.append("LOANS PORTFOLIO:\n");
                    report.append("├─ Total Active Loans: ").append(rs.getInt("total")).append("\n");
                    report.append("├─ Total Loan Amount: $").append(df.format(rs.getDouble("totalAmount"))).append("\n");
                    report.append("└─ Average Loan: $").append(df.format(rs.getDouble("avgAmount"))).append("\n\n");
                }
            }
            
            // Branches Summary
            String branchesSql = "SELECT COUNT(*) as total FROM Branch";
            try (PreparedStatement stmt = conn.prepareStatement(branchesSql);
                 ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    report.append("BRANCHES:\n");
                    report.append("└─ Total Branches: ").append(rs.getInt("total")).append("\n\n");
                }
            }
            
            // Cards Summary
            String cardsSql = "SELECT COUNT(*) as total, CardType FROM Card GROUP BY CardType";
            try (PreparedStatement stmt = conn.prepareStatement(cardsSql);
                 ResultSet rs = stmt.executeQuery()) {
                report.append("CARD INVENTORY:\n");
                while (rs.next()) {
                    report.append("├─ ").append(rs.getString("CardType")).append(" Cards: ")
                          .append(rs.getInt("total")).append("\n");
                }
            }
            
        } catch (SQLException ex) {
            report.append("Error generating report: ").append(ex.getMessage());
        }
        
        txtReport.setText(report.toString());
    }
    
    private void generateAccountSummary() {
        StringBuilder report = new StringBuilder();
        DecimalFormat df = new DecimalFormat("#,##0.00");
        
        report.append("ACCOUNT SUMMARY REPORT\n");
        report.append("Generated on: ").append(new java.util.Date()).append("\n");
        report.append(repeatString("=", 80)).append("\n\n");
        
        String sql = "SELECT a.AccountNumber, a.AccountType, a.Balance, a.Status, a.CreatedAt, " +
                    "ah.FullName, ah.Email " +
                    "FROM Account a " +
                    "JOIN AccountHolder ah ON a.AccountHolderID = ah.AccountHolderID " +
                    "ORDER BY a.Balance DESC";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            report.append(String.format("%-15s %-12s %-20s %12s %-10s %s\n", 
                "Account No", "Type", "Holder Name", "Balance", "Status", "Created"));
            report.append(repeatString("-", 80)).append("\n");
            
            double totalBalance = 0;
            int count = 0;
            
            while (rs.next()) {
                count++;
                totalBalance += rs.getDouble("Balance");
                report.append(String.format("%-15s %-12s %-20s $%11s %-10s %s\n",
                    rs.getString("AccountNumber"),
                    rs.getString("AccountType"),
                    shortenName(rs.getString("FullName"), 18),
                    df.format(rs.getDouble("Balance")),
                    rs.getString("Status"),
                    rs.getDate("CreatedAt")
                ));
            }
            
            report.append("\nSUMMARY:\n");
            report.append("├─ Total Accounts: ").append(count).append("\n");
            report.append("└─ Total Balance: $").append(df.format(totalBalance)).append("\n");
            
        } catch (SQLException ex) {
            report.append("Error generating account summary: ").append(ex.getMessage());
        }
        
        txtReport.setText(report.toString());
    }
    
    private void generateTransactionHistory() {
        StringBuilder report = new StringBuilder();
        DecimalFormat df = new DecimalFormat("#,##0.00");
        
        report.append("TRANSACTION HISTORY REPORT\n");
        report.append("Generated on: ").append(new java.util.Date()).append("\n");
        report.append(repeatString("=", 80)).append("\n\n");
        
        String sql = "SELECT t.TransactionID, t.TransactionType, t.Amount, t.Description, " +
                    "t.TransactionDate, t.Status, a.AccountNumber " +
                    "FROM Transaction t " +
                    "JOIN Account a ON t.AccountID = a.AccountID " +
                    "ORDER BY t.TransactionDate DESC LIMIT 50";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            report.append(String.format("%-5s %-12s %-15s %10s %-20s %-10s %s\n", 
                "ID", "Type", "Account", "Amount", "Description", "Status", "Date"));
            report.append(repeatString("-", 80)).append("\n");
            
            int count = 0;
            double totalAmount = 0;
            
            while (rs.next()) {
                count++;
                totalAmount += rs.getDouble("Amount");
                report.append(String.format("%-5s %-12s %-15s $%9s %-20s %-10s %s\n",
                    rs.getInt("TransactionID"),
                    rs.getString("TransactionType"),
                    rs.getString("AccountNumber"),
                    df.format(rs.getDouble("Amount")),
                    shortenText(rs.getString("Description"), 18),
                    rs.getString("Status"),
                    rs.getTimestamp("TransactionDate")
                ));
            }
            
            report.append("\nSUMMARY (Last 50 Transactions):\n");
            report.append("├─ Total Transactions: ").append(count).append("\n");
            report.append("└─ Total Amount: $").append(df.format(totalAmount)).append("\n");
            
        } catch (SQLException ex) {
            report.append("Error generating transaction history: ").append(ex.getMessage());
        }
        
        txtReport.setText(report.toString());
    }
    
    private void generateBranchPerformance() {
        StringBuilder report = new StringBuilder();
        
        report.append("BRANCH PERFORMANCE REPORT\n");
        report.append("Generated on: ").append(new java.util.Date()).append("\n");
        report.append(repeatString("=", 80)).append("\n\n");
        
        String sql = "SELECT BranchName, Address, Phone, Email, ManagerName, CreatedAt " +
                    "FROM Branch ORDER BY BranchName";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                report.append("BRANCH: ").append(rs.getString("BranchName")).append("\n");
                report.append("├─ Manager: ").append(rs.getString("ManagerName")).append("\n");
                report.append("├─ Phone: ").append(rs.getString("Phone")).append("\n");
                report.append("├─ Email: ").append(rs.getString("Email")).append("\n");
                report.append("├─ Address: ").append(rs.getString("Address")).append("\n");
                report.append("└─ Established: ").append(rs.getDate("CreatedAt")).append("\n\n");
            }
            
            if (!report.toString().contains("BRANCH:")) {
                report.append("No branches found in the system.\n");
            }
            
        } catch (SQLException ex) {
            report.append("Error generating branch report: ").append(ex.getMessage());
        }
        
        txtReport.setText(report.toString());
    }
    
    private void generateLoanPortfolio() {
        StringBuilder report = new StringBuilder();
        DecimalFormat df = new DecimalFormat("#,##0.00");
        
        report.append("LOAN PORTFOLIO REPORT\n");
        report.append("Generated on: ").append(new java.util.Date()).append("\n");
        report.append(repeatString("=", 80)).append("\n\n");
        
        String sql = "SELECT l.LoanID, l.LoanType, l.Amount, l.InterestRate, l.Duration, " +
                    "l.StartDate, l.Status, ah.FullName " +
                    "FROM Loan l " +
                    "JOIN AccountHolder ah ON l.AccountHolderID = ah.AccountHolderID " +
                    "ORDER BY l.Amount DESC";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            report.append(String.format("%-12s %-15s %-20s %10s %6s %8s %-12s %s\n", 
                "Loan ID", "Type", "Customer", "Amount", "Rate", "Months", "Status", "Start Date"));
            report.append(repeatString("-", 80)).append("\n");
            
            double totalAmount = 0;
            int count = 0;
            
            while (rs.next()) {
                count++;
                totalAmount += rs.getDouble("Amount");
                report.append(String.format("%-12s %-15s %-20s $%9s %5s%% %8s %-12s %s\n",
                    rs.getString("LoanID"),
                    rs.getString("LoanType"),
                    shortenName(rs.getString("FullName"), 18),
                    df.format(rs.getDouble("Amount")),
                    rs.getDouble("InterestRate"),
                    rs.getInt("Duration"),
                    rs.getString("Status"),
                    rs.getDate("StartDate")
                ));
            }
            
            report.append("\nLOAN PORTFOLIO SUMMARY:\n");
            report.append("├─ Total Loans: ").append(count).append("\n");
            report.append("└─ Total Amount: $").append(df.format(totalAmount)).append("\n");
            
        } catch (SQLException ex) {
            report.append("Error generating loan portfolio: ").append(ex.getMessage());
        }
        
        txtReport.setText(report.toString());
    }
    
    private void generateCardInventory() {
        StringBuilder report = new StringBuilder();
        
        report.append("CARD INVENTORY REPORT\n");
        report.append("Generated on: ").append(new java.util.Date()).append("\n");
        report.append(repeatString("=", 80)).append("\n\n");
        
        String sql = "SELECT c.CardNumber, c.CardType, c.ExpiryDate, c.Status, c.IssuedDate, " +
                    "a.AccountNumber, ah.FullName " +
                    "FROM Card c " +
                    "JOIN Account a ON c.AccountID = a.AccountID " +
                    "JOIN AccountHolder ah ON a.AccountHolderID = ah.AccountHolderID " +
                    "ORDER BY c.IssuedDate DESC";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            report.append(String.format("%-20s %-8s %-12s %-10s %-12s %-15s %s\n", 
                "Card Number", "Type", "Expiry", "Status", "Issued", "Account", "Holder"));
            report.append(repeatString("-", 80)).append("\n");
            
            int count = 0;
            
            while (rs.next()) {
                count++;
                String cardNumber = formatCardNumber(rs.getString("CardNumber"));
                report.append(String.format("%-20s %-8s %-12s %-10s %-12s %-15s %s\n",
                    cardNumber,
                    rs.getString("CardType"),
                    rs.getDate("ExpiryDate"),
                    rs.getString("Status"),
                    rs.getDate("IssuedDate"),
                    rs.getString("AccountNumber"),
                    shortenName(rs.getString("FullName"), 12)
                ));
            }
            
            report.append("\nCARD INVENTORY SUMMARY:\n");
            report.append("└─ Total Cards: ").append(count).append("\n");
            
        } catch (SQLException ex) {
            report.append("Error generating card inventory: ").append(ex.getMessage());
        }
        
        txtReport.setText(report.toString());
    }
    
    private void generateCustomerStatistics() {
        StringBuilder report = new StringBuilder();
        
        report.append("CUSTOMER STATISTICS REPORT\n");
        report.append("Generated on: ").append(new java.util.Date()).append("\n");
        report.append(repeatString("=", 80)).append("\n\n");
        
        String sql = "SELECT Role, COUNT(*) as count FROM AccountHolder GROUP BY Role";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            report.append("USER STATISTICS:\n");
            int totalUsers = 0;
            while (rs.next()) {
                totalUsers += rs.getInt("count");
                report.append("├─ ").append(rs.getString("Role")).append("s: ")
                      .append(rs.getInt("count")).append("\n");
            }
            report.append("└─ Total Users: ").append(totalUsers).append("\n\n");
            
        } catch (SQLException ex) {
            report.append("Error generating customer statistics: ").append(ex.getMessage());
        }
        
        txtReport.setText(report.toString());
    }
    
    // Helper methods
    private String shortenName(String name, int maxLength) {
        if (name.length() <= maxLength) return name;
        return name.substring(0, maxLength - 3) + "...";
    }
    
    private String shortenText(String text, int maxLength) {
        if (text == null) return "N/A";
        if (text.length() <= maxLength) return text;
        return text.substring(0, maxLength - 3) + "...";
    }
    
    private String formatCardNumber(String cardNumber) {
        if (cardNumber == null || cardNumber.length() != 16) return cardNumber;
        return cardNumber.substring(0, 4) + " " + cardNumber.substring(4, 8) + " " + 
               cardNumber.substring(8, 12) + " " + cardNumber.substring(12, 16);
    }
    
    // Replacement for String.repeat() method (Java 8 compatible)
    private String repeatString(String str, int count) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < count; i++) {
            sb.append(str);
        }
        return sb.toString();
    }
}