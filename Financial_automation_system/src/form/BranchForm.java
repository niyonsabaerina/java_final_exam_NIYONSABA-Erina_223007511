package form;

import utilities.DBConnection;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;

public class BranchForm extends JFrame {
    private JTextField txtBranchName, txtAddress, txtPhone, txtEmail, txtManagerName;
    private JButton btnSave, btnClear, btnViewBranches, btnUpdate, btnDelete;
    private JComboBox<String> cmbBranches;

    public BranchForm() {
        setTitle("Branch Management");
        setSize(700, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Title
        JLabel titleLabel = new JLabel("Branch Information Management", JLabel.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setForeground(new Color(25, 25, 112));
        mainPanel.add(titleLabel, BorderLayout.NORTH);
        
        // Center panel with form and list
        JPanel centerPanel = new JPanel(new GridLayout(1, 2, 20, 0));
        
        // Left panel - Form
        JPanel formPanel = new JPanel(new GridLayout(7, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createTitledBorder("Branch Details"));
        
        formPanel.add(new JLabel("Select Branch:"));
        cmbBranches = new JComboBox<>();
        loadBranchesComboBox(); // Load branches on startup
        formPanel.add(cmbBranches);
        
        formPanel.add(new JLabel("Branch Name:"));
        txtBranchName = new JTextField();
        formPanel.add(txtBranchName);
        
        formPanel.add(new JLabel("Address:"));
        txtAddress = new JTextField();
        formPanel.add(txtAddress);
        
        formPanel.add(new JLabel("Phone:"));
        txtPhone = new JTextField();
        formPanel.add(txtPhone);
        
        formPanel.add(new JLabel("Email:"));
        txtEmail = new JTextField();
        formPanel.add(txtEmail);
        
        formPanel.add(new JLabel("Manager Name:"));
        txtManagerName = new JTextField();
        formPanel.add(txtManagerName);
        
        centerPanel.add(formPanel);
        
        // Right panel - Buttons
        JPanel buttonPanel = new JPanel(new GridLayout(6, 1, 10, 10));
        buttonPanel.setBorder(BorderFactory.createTitledBorder("Actions"));
        
        btnSave = createButton(" Save New Branch", new Color(46, 139, 87));
        btnUpdate = createButton(" Update Branch", new Color(70, 130, 180));
        btnDelete = createButton(" Delete Branch", new Color(178, 34, 34));
        btnViewBranches = createButton(" View All Branches", new Color(147, 112, 219));
        btnClear = createButton(" Clear Form", new Color(210, 105, 30));
        
        buttonPanel.add(btnSave);
        buttonPanel.add(btnUpdate);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnViewBranches);
        buttonPanel.add(btnClear);
        
        centerPanel.add(buttonPanel);
        
        mainPanel.add(centerPanel, BorderLayout.CENTER);
        
        add(mainPanel);
        
        // Action listeners
        cmbBranches.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if (cmbBranches.getItemCount() > 0) {
                    loadSelectedBranch();
                }
            }
        });
        
        btnSave.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                saveBranch();
            }
        });
        
        btnUpdate.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                updateBranch();
            }
        });
        
        btnDelete.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                deleteBranch();
            }
        });
        
        btnViewBranches.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                viewAllBranches();
            }
        });
        
        btnClear.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                clearForm();
            }
        });
        
        setVisible(true);
    }
    
    private JButton createButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(10, 5, 10, 5));
        return button;
    }
    
    private void loadBranchesComboBox() {
        String sql = "SELECT BranchID, BranchName FROM Branch ORDER BY BranchName";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            // Store current selection
            String currentSelection = cmbBranches.getItemCount() > 0 ? (String) cmbBranches.getSelectedItem() : null;
            
            cmbBranches.removeAllItems();
            
            // Check if there are any branches
            boolean hasBranches = false;
            while (rs.next()) {
                String displayText = rs.getString("BranchName") + " (ID: " + rs.getInt("BranchID") + ")";
                cmbBranches.addItem(displayText);
                hasBranches = true;
            }
            
            // If no branches found, add default item
            if (!hasBranches) {
                cmbBranches.addItem("-- No Branches Found --");
            }
            
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading branches: " + ex.getMessage());
            cmbBranches.addItem("-- Error Loading --");
        }
    }
    
    private void loadSelectedBranch() {
        String selected = (String) cmbBranches.getSelectedItem();
        if (selected == null || selected.equals("-- No Branches Found --") || selected.equals("-- Error Loading --")) {
            clearForm();
            return;
        }
        
        // Extract BranchID from the selection
        int branchId = extractBranchId(selected);
        if (branchId == -1) {
            clearForm();
            return;
        }
        
        String sql = "SELECT * FROM Branch WHERE BranchID = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, branchId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                txtBranchName.setText(rs.getString("BranchName"));
                txtAddress.setText(rs.getString("Address"));
                txtPhone.setText(rs.getString("Phone"));
                txtEmail.setText(rs.getString("Email"));
                txtManagerName.setText(rs.getString("ManagerName"));
            }
            
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading branch: " + ex.getMessage());
        }
    }
    
    private int extractBranchId(String selection) {
        try {
            int start = selection.lastIndexOf("(ID: ") + 5;
            int end = selection.lastIndexOf(")");
            return Integer.parseInt(selection.substring(start, end));
        } catch (Exception e) {
            return -1;
        }
    }
    
    private void saveBranch() {
        if (!validateForm()) return;
        
        String sql = "INSERT INTO Branch (BranchName, Address, Phone, Email, ManagerName) VALUES (?, ?, ?, ?, ?)";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, txtBranchName.getText().trim());
            stmt.setString(2, txtAddress.getText().trim());
            stmt.setString(3, txtPhone.getText().trim());
            stmt.setString(4, txtEmail.getText().trim());
            stmt.setString(5, txtManagerName.getText().trim());
            
            int rows = stmt.executeUpdate();
            if (rows > 0) {
                JOptionPane.showMessageDialog(this,
                    " Branch created successfully!\n\n" +
                    "Branch: " + txtBranchName.getText().trim() + "\n" +
                    "Manager: " + txtManagerName.getText().trim(),
                    "Success", JOptionPane.INFORMATION_MESSAGE);
                clearForm();
                loadBranchesComboBox();
            }
            
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                " Error creating branch: " + ex.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void updateBranch() {
        String selected = (String) cmbBranches.getSelectedItem();
        if (selected == null || selected.equals("-- No Branches Found --") || selected.equals("-- Error Loading --")) {
            JOptionPane.showMessageDialog(this, "Please select a branch to update");
            return;
        }
        
        if (!validateForm()) return;
        
        int branchId = extractBranchId(selected);
        if (branchId == -1) return;
        
        String sql = "UPDATE Branch SET BranchName = ?, Address = ?, Phone = ?, Email = ?, ManagerName = ? WHERE BranchID = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, txtBranchName.getText().trim());
            stmt.setString(2, txtAddress.getText().trim());
            stmt.setString(3, txtPhone.getText().trim());
            stmt.setString(4, txtEmail.getText().trim());
            stmt.setString(5, txtManagerName.getText().trim());
            stmt.setInt(6, branchId);
            
            int rows = stmt.executeUpdate();
            if (rows > 0) {
                JOptionPane.showMessageDialog(this,
                    "✅ Branch updated successfully!",
                    "Success", JOptionPane.INFORMATION_MESSAGE);
                loadBranchesComboBox();
            }
            
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                "❌ Error updating branch: " + ex.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void deleteBranch() {
        String selected = (String) cmbBranches.getSelectedItem();
        if (selected == null || selected.equals("-- No Branches Found --") || selected.equals("-- Error Loading --")) {
            JOptionPane.showMessageDialog(this, "Please select a branch to delete");
            return;
        }
        
        int branchId = extractBranchId(selected);
        if (branchId == -1) return;
        
        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to delete this branch?\n" +
            "Branch: " + txtBranchName.getText().trim() + "\n" +
            "This action cannot be undone!",
            "Confirm Deletion", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        
        if (confirm != JOptionPane.YES_OPTION) return;
        
        String sql = "DELETE FROM Branch WHERE BranchID = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, branchId);
            int rows = stmt.executeUpdate();
            
            if (rows > 0) {
                JOptionPane.showMessageDialog(this,
                    "✅ Branch deleted successfully!",
                    "Success", JOptionPane.INFORMATION_MESSAGE);
                clearForm();
                loadBranchesComboBox();
            }
            
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                "❌ Error deleting branch: " + ex.getMessage() + 
                "\n\nMake sure no accounts are associated with this branch.",
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void viewAllBranches() {
        String sql = "SELECT * FROM Branch ORDER BY BranchName";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            StringBuilder branches = new StringBuilder("All Branches:\n\n");
            boolean hasBranches = false;
            
            while (rs.next()) {
                hasBranches = true;
                branches.append("ID: ").append(rs.getInt("BranchID"))
                       .append(" | Name: ").append(rs.getString("BranchName"))
                       .append("\nAddress: ").append(rs.getString("Address"))
                       .append("\nPhone: ").append(rs.getString("Phone"))
                       .append(" | Email: ").append(rs.getString("Email"))
                       .append("\nManager: ").append(rs.getString("ManagerName"))
                       .append("\nCreated: ").append(rs.getTimestamp("CreatedAt"))
                       .append("\n────────────────────────────\n");
            }
            
            if (!hasBranches) {
                branches.append("No branches found in the system.\n");
                branches.append("Create your first branch using the form!");
            }
            
            JTextArea textArea = new JTextArea(branches.toString());
            textArea.setEditable(false);
            JScrollPane scrollPane = new JScrollPane(textArea);
            scrollPane.setPreferredSize(new Dimension(600, 400));
            
            JOptionPane.showMessageDialog(this, scrollPane, "All Branches", JOptionPane.INFORMATION_MESSAGE);
            
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading branches: " + ex.getMessage());
        }
    }
    
    private boolean validateForm() {
        if (txtBranchName.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter branch name");
            return false;
        }
        if (txtAddress.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter address");
            return false;
        }
        if (txtManagerName.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter manager name");
            return false;
        }
        return true;
    }
    
    private void clearForm() {
        txtBranchName.setText("");
        txtAddress.setText("");
        txtPhone.setText("");
        txtEmail.setText("");
        txtManagerName.setText("");
        
        // Only set selection if there are items in the combo box
        if (cmbBranches.getItemCount() > 0) {
            cmbBranches.setSelectedIndex(0);
        }
    }
}