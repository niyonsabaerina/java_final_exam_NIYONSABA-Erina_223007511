package form;

import utilities.DBConnection;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;

public class TransactionForm extends JFrame {
    private JTextField txtAccountNumber, txtAmount, txtDescription;
    private JComboBox<String> cmbTransactionType;
    private JButton btnProcess, btnClear, btnViewBalance, btnViewAccounts;

    public TransactionForm() {
        setTitle("Process Transaction");
        setSize(600, 450);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        
        JPanel mainPanel = new JPanel(new GridLayout(7, 2, 10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        mainPanel.add(new JLabel("Account Number:"));
        JPanel accountPanel = new JPanel(new BorderLayout());
        txtAccountNumber = new JTextField();
        accountPanel.add(txtAccountNumber, BorderLayout.CENTER);
        
        btnViewAccounts = new JButton("View Accounts");
        btnViewAccounts.setBackground(new Color(70, 130, 180));
        btnViewAccounts.setForeground(Color.WHITE);
        accountPanel.add(btnViewAccounts, BorderLayout.EAST);
        mainPanel.add(accountPanel);
        
        mainPanel.add(new JLabel("Transaction Type:"));
        cmbTransactionType = new JComboBox<>(new String[]{"Deposit", "Withdrawal"});
        mainPanel.add(cmbTransactionType);
        
        mainPanel.add(new JLabel("Amount:"));
        txtAmount = new JTextField();
        mainPanel.add(txtAmount);
        
        mainPanel.add(new JLabel("Description:"));
        txtDescription = new JTextField();
        mainPanel.add(txtDescription);
        
        btnViewBalance = new JButton("Check Balance");
        btnProcess = new JButton("Process Transaction");
        btnClear = new JButton("Clear");
        
        mainPanel.add(btnViewBalance);
        mainPanel.add(btnProcess);
        mainPanel.add(btnClear);
        mainPanel.add(new JLabel()); // Empty cell
        
        add(mainPanel);
        
        // Action listeners
        btnViewAccounts.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                showAvailableAccounts();
            }
        });
        
        btnViewBalance.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                checkBalance();
            }
        });
        
        btnProcess.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                processTransaction();
            }
        });
        
        btnClear.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                clearFields();
            }
        });
        
        setVisible(true);
    }
    
    private void showAvailableAccounts() {
        String sql = "SELECT a.AccountNumber, a.Balance, a.AccountType, a.Status, ah.FullName " +
                     "FROM Account a " +
                     "JOIN AccountHolder ah ON a.AccountHolderID = ah.AccountHolderID " +
                     "ORDER BY a.CreatedAt DESC";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            StringBuilder accounts = new StringBuilder("Available Accounts:\n\n");
            while (rs.next()) {
                accounts.append("Account: ").append(rs.getString("AccountNumber"))
                       .append(" | Holder: ").append(rs.getString("FullName"))
                       .append(" | Type: ").append(rs.getString("AccountType"))
                       .append(" | Balance: $").append(rs.getDouble("Balance"))
                       .append(" | Status: ").append(rs.getString("Status"))
                       .append("\n");
            }
            
            JTextArea textArea = new JTextArea(accounts.toString());
            textArea.setEditable(false);
            JScrollPane scrollPane = new JScrollPane(textArea);
            scrollPane.setPreferredSize(new Dimension(500, 300));
            
            JOptionPane.showMessageDialog(this, scrollPane, "Available Accounts", JOptionPane.INFORMATION_MESSAGE);
            
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading accounts: " + ex.getMessage());
        }
    }
    
    private void checkBalance() {
        String accountNumber = txtAccountNumber.getText().trim();
        
        if (accountNumber.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter an account number");
            return;
        }
        
        String sql = "SELECT a.AccountNumber, a.Balance, a.AccountType, a.Status, ah.FullName " +
                     "FROM Account a " +
                     "JOIN AccountHolder ah ON a.AccountHolderID = ah.AccountHolderID " +
                     "WHERE a.AccountNumber = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, accountNumber);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                double balance = rs.getDouble("Balance");
                String accType = rs.getString("AccountType");
                String status = rs.getString("Status");
                String holderName = rs.getString("FullName");
                
                JOptionPane.showMessageDialog(this,
                    "Account Details:\n\n" +
                    "Account Number: " + accountNumber + "\n" +
                    "Account Holder: " + holderName + "\n" +
                    "Type: " + accType + "\n" +
                    "Status: " + status + "\n" +
                    "Current Balance: $" + balance);
            } else {
                JOptionPane.showMessageDialog(this, 
                    "Account not found: " + accountNumber + 
                    "\n\nClick 'View Accounts' to see available accounts.");
            }
            
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage());
        }
    }
    
    private void processTransaction() {
        String accountNumber = txtAccountNumber.getText().trim();
        String amountText = txtAmount.getText().trim();
        String description = txtDescription.getText().trim();
        String transactionType = (String) cmbTransactionType.getSelectedItem();
        
        if (accountNumber.isEmpty() || amountText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter account number and amount");
            return;
        }
        
        try {
            double amount = Double.parseDouble(amountText);
            
            if (amount <= 0) {
                JOptionPane.showMessageDialog(this, "Amount must be greater than 0");
                return;
            }
            
            // Process the transaction
            if (transactionType.equals("Deposit")) {
                processDeposit(accountNumber, amount, description);
            } else if (transactionType.equals("Withdrawal")) {
                processWithdrawal(accountNumber, amount, description);
            }
            
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter a valid amount");
        }
    }
    
    private void processDeposit(String accountNumber, double amount, String description) {
        String updateSql = "UPDATE Account SET Balance = Balance + ? WHERE AccountNumber = ?";
        String insertSql = "INSERT INTO Transaction (AccountID, TransactionType, Amount, Description, Status) " +
                          "SELECT AccountID, 'Deposit', ?, ?, 'Completed' FROM Account WHERE AccountNumber = ?";
        
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false); // Start transaction
            
            try (PreparedStatement updateStmt = conn.prepareStatement(updateSql);
                 PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
                
                // Update account balance
                updateStmt.setDouble(1, amount);
                updateStmt.setString(2, accountNumber);
                int updateRows = updateStmt.executeUpdate();
                
                if (updateRows == 0) {
                    JOptionPane.showMessageDialog(this, 
                        "Account not found: " + accountNumber + 
                        "\n\nClick 'View Accounts' to see available accounts.");
                    conn.rollback();
                    return;
                }
                
                // Record transaction
                insertStmt.setDouble(1, amount);
                insertStmt.setString(2, description.isEmpty() ? "Deposit" : description);
                insertStmt.setString(3, accountNumber);
                insertStmt.executeUpdate();
                
                conn.commit(); // Commit transaction
                
                // Get new balance
                String balanceSql = "SELECT Balance FROM Account WHERE AccountNumber = ?";
                try (PreparedStatement balanceStmt = conn.prepareStatement(balanceSql)) {
                    balanceStmt.setString(1, accountNumber);
                    ResultSet rs = balanceStmt.executeQuery();
                    
                    if (rs.next()) {
                        double newBalance = rs.getDouble("Balance");
                        JOptionPane.showMessageDialog(this,
                            "Deposit successful!\n\n" +
                            "Account: " + accountNumber + "\n" +
                            "Amount: $" + amount + "\n" +
                            "New Balance: $" + newBalance + "\n" +
                            "Description: " + (description.isEmpty() ? "Deposit" : description));
                        clearFields();
                    }
                }
                
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            }
            
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Transaction failed: " + ex.getMessage());
        }
    }
    
    private void processWithdrawal(String accountNumber, double amount, String description) {
        // First check if sufficient balance exists
        String checkSql = "SELECT Balance, Status FROM Account WHERE AccountNumber = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
            
            checkStmt.setString(1, accountNumber);
            ResultSet rs = checkStmt.executeQuery();
            
            if (!rs.next()) {
                JOptionPane.showMessageDialog(this, 
                    "Account not found: " + accountNumber + 
                    "\n\nClick 'View Accounts' to see available accounts.");
                return;
            }
            
            String status = rs.getString("Status");
            if (!"Active".equals(status)) {
                JOptionPane.showMessageDialog(this, 
                    "Account is not active: " + accountNumber + 
                    "\nStatus: " + status);
                return;
            }
            
            double currentBalance = rs.getDouble("Balance");
            if (currentBalance < amount) {
                JOptionPane.showMessageDialog(this,
                    "Insufficient funds!\n\n" +
                    "Account: " + accountNumber + "\n" +
                    "Current Balance: $" + currentBalance + "\n" +
                    "Withdrawal Amount: $" + amount);
                return;
            }
            
            // Process withdrawal
            String updateSql = "UPDATE Account SET Balance = Balance - ? WHERE AccountNumber = ?";
            String insertSql = "INSERT INTO Transaction (AccountID, TransactionType, Amount, Description, Status) " +
                              "SELECT AccountID, 'Withdrawal', ?, ?, 'Completed' FROM Account WHERE AccountNumber = ?";
            
            conn.setAutoCommit(false);
            
            try (PreparedStatement updateStmt = conn.prepareStatement(updateSql);
                 PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
                
                // Update account balance
                updateStmt.setDouble(1, amount);
                updateStmt.setString(2, accountNumber);
                updateStmt.executeUpdate();
                
                // Record transaction
                insertStmt.setDouble(1, amount);
                insertStmt.setString(2, description.isEmpty() ? "Withdrawal" : description);
                insertStmt.setString(3, accountNumber);
                insertStmt.executeUpdate();
                
                conn.commit();
                
                JOptionPane.showMessageDialog(this,
                    "Withdrawal successful!\n\n" +
                    "Account: " + accountNumber + "\n" +
                    "Amount: $" + amount + "\n" +
                    "New Balance: $" + (currentBalance - amount) + "\n" +
                    "Description: " + (description.isEmpty() ? "Withdrawal" : description));
                clearFields();
                
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            }
            
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Withdrawal failed: " + ex.getMessage());
        }
    }
    
    private void clearFields() {
        txtAccountNumber.setText("");
        txtAmount.setText("");
        txtDescription.setText("");
    }
}