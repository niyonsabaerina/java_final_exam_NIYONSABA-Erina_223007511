package form;

import utilities.DBConnection;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;

public class AccountForm extends JFrame {
    private JTextField txtHolderID, txtBalance;
    private JComboBox<String> cmbAccountType, cmbStatus;
    private JButton btnSave, btnClear, btnTest;

    public AccountForm() {
        setTitle("Create New Account - TEST");
        setSize(450, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        
        JPanel mainPanel = new JPanel(new GridLayout(6, 2, 10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        mainPanel.add(new JLabel("Account Holder ID:"));
        txtHolderID = new JTextField();
        mainPanel.add(txtHolderID);
        
        mainPanel.add(new JLabel("Initial Balance:"));
        txtBalance = new JTextField();
        mainPanel.add(txtBalance);
        
        mainPanel.add(new JLabel("Account Type:"));
        cmbAccountType = new JComboBox<>(new String[]{"Savings", "Current", "Fixed Deposit"});
        mainPanel.add(cmbAccountType);
        
        mainPanel.add(new JLabel("Status:"));
        cmbStatus = new JComboBox<>(new String[]{"Active", "Inactive", "Closed"});
        mainPanel.add(cmbStatus);
        
        btnSave = new JButton("Save Account");
        btnClear = new JButton("Clear");
        btnTest = new JButton("Test Connection");
        
        mainPanel.add(btnSave);
        mainPanel.add(btnClear);
        mainPanel.add(btnTest);
        mainPanel.add(new JLabel()); // Empty cell
        
        add(mainPanel);
        
        // Action listeners
        btnSave.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                saveAccount();
            }
        });
        
        btnClear.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                clearFields();
            }
        });
        
        btnTest.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                testDatabase();
            }
        });
        
        setVisible(true);
    }
    
    private void testDatabase() {
        try {
            // Test 1: Check connection
            try (Connection conn = DBConnection.getConnection()) {
                if (conn != null) {
                    JOptionPane.showMessageDialog(this, " Database connection OK");
                }
            }
            
            // Test 2: Check AccountHolder table
            String sql = "SELECT AccountHolderID, Username FROM AccountHolder LIMIT 5";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql);
                 ResultSet rs = stmt.executeQuery()) {
                
                StringBuilder users = new StringBuilder("Existing Users:\n");
                while (rs.next()) {
                    users.append("ID: ").append(rs.getInt("AccountHolderID"))
                         .append(" - ").append(rs.getString("Username")).append("\n");
                }
                JOptionPane.showMessageDialog(this, users.toString());
            }
            
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, " Test failed: " + ex.getMessage());
        }
    }
    
    private void saveAccount() {
        // Validate inputs
        if (txtHolderID.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter Account Holder ID");
            return;
        }
        
        String balanceText = txtBalance.getText().trim();
        if (balanceText.isEmpty()) {
            balanceText = "0.00"; // Use default
        }
        
        try {
            int holderID = Integer.parseInt(txtHolderID.getText().trim());
            double balance = Double.parseDouble(balanceText);
            String type = (String) cmbAccountType.getSelectedItem();
            String status = (String) cmbStatus.getSelectedItem();
            
            // First, verify the AccountHolder exists
            if (!verifyAccountHolderExists(holderID)) {
                JOptionPane.showMessageDialog(this, 
                    " Account Holder ID " + holderID + " does not exist!\n" +
                    "Please use a valid Account Holder ID from the system.");
                return;
            }
            
            // Generate account number
            String accountNumber = "ACC" + System.currentTimeMillis();
            
            String sql = "INSERT INTO Account (AccountHolderID, AccountNumber, AccountType, Balance, Status) VALUES (?, ?, ?, ?, ?)";
            
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {
                
                stmt.setInt(1, holderID);
                stmt.setString(2, accountNumber);
                stmt.setString(3, type);
                stmt.setDouble(4, balance);
                stmt.setString(5, status);
                
                int rows = stmt.executeUpdate();
                if (rows > 0) {
                    JOptionPane.showMessageDialog(this,
                        "Account created successfully!\n\n" +
                        "Account Number: " + accountNumber + "\n" +
                        "Holder ID: " + holderID + "\n" +
                        "Type: " + type + "\n" +
                        "Balance: $" + balance);
                    clearFields();
                }
                
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, 
                    " Database error: " + ex.getMessage() + 
                    "\n\nSQL State: " + ex.getSQLState());
                ex.printStackTrace();
            }
            
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, 
                " Please enter valid numbers:\n" +
                "- Holder ID must be a whole number\n" +
                "- Balance must be a number (e.g., 1000.50)");
        }
    }
    
    private boolean verifyAccountHolderExists(int holderID) {
        String sql = "SELECT COUNT(*) as count FROM AccountHolder WHERE AccountHolderID = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, holderID);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt("count") > 0;
            }
            
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error checking AccountHolder: " + ex.getMessage());
        }
        
        return false;
    }
    
    private void clearFields() {
        txtHolderID.setText("");
        txtBalance.setText("");
        cmbAccountType.setSelectedIndex(0);
        cmbStatus.setSelectedIndex(0);
    }
}