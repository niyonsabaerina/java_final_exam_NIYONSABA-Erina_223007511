package form;

import javax.swing.*;

import panels.LoginPanel;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;
import utilities.DBConnection;

public class BranchInfo extends JFrame {
    private JTextArea branchInfoArea;
    private JScrollPane scrollPane;

    public BranchInfo() {
        setTitle("Branch Information");
        setSize(700, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        
        initializeUI();
        loadBranchInfo();
        setVisible(true);
    }
    
    private void initializeUI() {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Title
        JLabel titleLabel = new JLabel("Branch Information", JLabel.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setForeground(new Color(25, 25, 112));
        mainPanel.add(titleLabel, BorderLayout.NORTH);
        
        // Branch Info Area
        branchInfoArea = new JTextArea();
        branchInfoArea.setEditable(false);
        branchInfoArea.setFont(new Font("Consolas", Font.PLAIN, 14));
        branchInfoArea.setBackground(new Color(248, 248, 248));
        branchInfoArea.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        scrollPane = new JScrollPane(branchInfoArea);
        scrollPane.setBorder(BorderFactory.createTitledBorder("All Branches Information"));
        
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        
        // Close Button
        JPanel buttonPanel = new JPanel();
        JButton btnClose = new JButton("Close");
        btnClose.setBackground(new Color(220, 53, 69));
        btnClose.setForeground(Color.WHITE);
        btnClose.setFont(new Font("Segoe UI", Font.BOLD, 14));
        
        // FIX: Using traditional ActionListener instead of lambda
        btnClose.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });
        
        buttonPanel.add(btnClose);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
    }
    
    private void loadBranchInfo() {
        String sql = "SELECT * FROM Branch ORDER BY BranchName";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            StringBuilder info = new StringBuilder();
            boolean hasBranches = false;
            
            while (rs.next()) {
                hasBranches = true;
                info.append("____________________________________________________________\n");
                info.append("  Branch ID: ").append(rs.getInt("BranchID")).append("\n");
                info.append("  Branch Name: ").append(rs.getString("BranchName")).append("\n");
                info.append("  Address: ").append(rs.getString("Address")).append("\n");
                info.append("  Phone: ").append(rs.getString("Phone")).append("\n");
                info.append("  Email: ").append(rs.getString("Email")).append("\n");
                info.append("  Manager: ").append(rs.getString("ManagerName")).append("\n");
                
                Timestamp createdAt = rs.getTimestamp("CreatedAt");
                if (createdAt != null) {
                    info.append("  Created: ").append(createdAt).append("\n");
                }
                info.append("_______________________________________________________\n\n");
            }
            
            if (!hasBranches) {
                info.append("No branches found in the system.\n");
                info.append("Please contact administrator to add branches.");
            }
            
            branchInfoArea.setText(info.toString());
            branchInfoArea.setCaretPosition(0); // Scroll to top
            
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, 
                "Error loading branch information: " + ex.getMessage(),
                "Database Error", JOptionPane.ERROR_MESSAGE);
            branchInfoArea.setText("Error loading branch information. Please try again.");
        }
    }
    
    public static void main(String[] args) {
        // Set system look and feel
        try {
            UIManager.setLookAndFeel(UIManager.getLookAndFeel());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                new LoginPanel();
            }
        });
    }
}