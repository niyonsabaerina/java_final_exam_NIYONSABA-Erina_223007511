package form;

import utilities.DBConnection;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;

public class LoanForm extends JFrame {
    private JTextField txtHolderID, txtAmount, txtDuration;
    private JComboBox<String> cmbLoanType;
    private JLabel lblInterest;
    private JButton btnSave, btnClear;

    public LoanForm() {
        setTitle("Create New Loan");
        setSize(500, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        
        JPanel mainPanel = new JPanel(new GridLayout(6, 2, 10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        mainPanel.add(new JLabel("Account Holder ID:"));
        txtHolderID = new JTextField();
        mainPanel.add(txtHolderID);
        
        mainPanel.add(new JLabel("Loan Type:"));
        cmbLoanType = new JComboBox<>(new String[]{"Personal Loan", "Business Loan", "Mortgage", "Education Loan"});
        mainPanel.add(cmbLoanType);
        
        mainPanel.add(new JLabel("Loan Amount:"));
        txtAmount = new JTextField();
        mainPanel.add(txtAmount);
        
        mainPanel.add(new JLabel("Interest Rate:"));
        lblInterest = new JLabel("Select loan type");
        mainPanel.add(lblInterest);
        
        mainPanel.add(new JLabel("Duration (months):"));
        txtDuration = new JTextField();
        mainPanel.add(txtDuration);
        
        btnSave = new JButton("Save Loan");
        btnClear = new JButton("Clear");
        
        mainPanel.add(btnSave);
        mainPanel.add(btnClear);
        
        add(mainPanel);
        
        // Add action listeners
        cmbLoanType.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                updateInterestRate();
            }
        });
        
        btnSave.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                saveLoan();
            }
        });
        
        btnClear.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                clearFields();
            }
        });
        
        setVisible(true);
    }
    
    private void updateInterestRate() {
        String loanType = (String) cmbLoanType.getSelectedItem();
        double interest = 0.0;
        
        if (loanType.equals("Personal Loan")) interest = 12.0;
        else if (loanType.equals("Business Loan")) interest = 10.0;
        else if (loanType.equals("Mortgage")) interest = 8.5;
        else if (loanType.equals("Education Loan")) interest = 7.0;
        
        lblInterest.setText(interest + " %");
    }
    
    private void saveLoan() {
        try {
            int holderID = Integer.parseInt(txtHolderID.getText().trim());
            double amount = Double.parseDouble(txtAmount.getText().trim());
            int duration = Integer.parseInt(txtDuration.getText().trim());
            String loanType = (String) cmbLoanType.getSelectedItem();
            double interestRate = Double.parseDouble(lblInterest.getText().replace(" %", ""));
            
            // Generate loan ID
            String loanID = "LN" + System.currentTimeMillis();
            
            String sql = "INSERT INTO Loan (LoanID, AccountHolderID, LoanType, Amount, InterestRate, Duration, StartDate) VALUES (?, ?, ?, ?, ?, ?, ?)";
            
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {
                
                stmt.setString(1, loanID);
                stmt.setInt(2, holderID);
                stmt.setString(3, loanType);
                stmt.setDouble(4, amount);
                stmt.setDouble(5, interestRate);
                stmt.setInt(6, duration);
                stmt.setDate(7, new Date(System.currentTimeMillis()));
                
                int rows = stmt.executeUpdate();
                if (rows > 0) {
                    JOptionPane.showMessageDialog(this,
                        "Loan created successfully!\nLoan ID: " + loanID,
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);
                    clearFields();
                }
                
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this,
                    "Database error: " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            }
            
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                "Please enter valid numbers for all fields",
                "Input Error",
                JOptionPane.WARNING_MESSAGE);
        }
    }
    
    private void clearFields() {
        txtHolderID.setText("");
        txtAmount.setText("");
        txtDuration.setText("");
        cmbLoanType.setSelectedIndex(0);
        lblInterest.setText("Select loan type");
    }
}