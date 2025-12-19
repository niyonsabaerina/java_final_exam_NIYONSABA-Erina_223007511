package form;

import utilities.DBConnection;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;
import java.util.Calendar;

public class CardForm extends JFrame {
    private JTextField txtAccountNumber, txtCardNumber, txtExpiryMonth, txtExpiryYear, txtCVV;
    private JComboBox<String> cmbCardType, cmbStatus, cmbAccounts;
    private JButton btnSave, btnClear, btnViewCards, btnGenerateCard, btnUpdate, btnDelete;

    public CardForm() {
        setTitle("Card Management");
        setSize(800, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Title
        JLabel titleLabel = new JLabel("💳 Card Management", JLabel.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setForeground(new Color(25, 25, 112));
        mainPanel.add(titleLabel, BorderLayout.NORTH);
        
        // Center panel with form
        JPanel centerPanel = new JPanel(new GridLayout(1, 2, 20, 0));
        
        // Left panel - Form
        JPanel formPanel = new JPanel(new GridLayout(9, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createTitledBorder("Card Details"));
        
        formPanel.add(new JLabel("Select Account:"));
        cmbAccounts = new JComboBox<>();
        cmbAccounts.addItem("-- Select Account --");
        loadAccountsComboBox();
        formPanel.add(cmbAccounts);
        
        formPanel.add(new JLabel("Card Number:"));
        JPanel cardNumberPanel = new JPanel(new BorderLayout());
        txtCardNumber = new JTextField();
        cardNumberPanel.add(txtCardNumber, BorderLayout.CENTER);
        btnGenerateCard = new JButton("Generate");
        btnGenerateCard.setBackground(new Color(70, 130, 180));
        btnGenerateCard.setForeground(Color.WHITE);
        cardNumberPanel.add(btnGenerateCard, BorderLayout.EAST);
        formPanel.add(cardNumberPanel);
        
        formPanel.add(new JLabel("Card Type:"));
        cmbCardType = new JComboBox<>(new String[]{"Debit", "Credit"});
        formPanel.add(cmbCardType);
        
        formPanel.add(new JLabel("Expiry Month:"));
        txtExpiryMonth = new JTextField();
        formPanel.add(txtExpiryMonth);
        
        formPanel.add(new JLabel("Expiry Year:"));
        txtExpiryYear = new JTextField();
        formPanel.add(txtExpiryYear);
        
        formPanel.add(new JLabel("CVV:"));
        txtCVV = new JTextField();
        formPanel.add(txtCVV);
        
        formPanel.add(new JLabel("Status:"));
        cmbStatus = new JComboBox<>(new String[]{"Active", "Inactive", "Blocked", "Expired"});
        formPanel.add(cmbStatus);
        
        centerPanel.add(formPanel);
        
        // Right panel - Buttons
        JPanel buttonPanel = new JPanel(new GridLayout(7, 1, 10, 10));
        buttonPanel.setBorder(BorderFactory.createTitledBorder("Actions"));
        
        btnSave = createButton("💾 Issue New Card", new Color(46, 139, 87));
        btnUpdate = createButton("✏️ Update Card", new Color(70, 130, 180));
        btnDelete = createButton("🗑️ Delete Card", new Color(178, 34, 34));
        btnViewCards = createButton("👁️ View All Cards", new Color(147, 112, 219));
        btnClear = createButton("🗒️ Clear Form", new Color(210, 105, 30));
        
        buttonPanel.add(btnSave);
        buttonPanel.add(btnUpdate);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnViewCards);
        buttonPanel.add(btnClear);
        
        centerPanel.add(buttonPanel);
        
        mainPanel.add(centerPanel, BorderLayout.CENTER);
        
        // Info panel at bottom
        JLabel infoLabel = new JLabel("💡 Tip: Use 'Generate' button to create a random card number", JLabel.CENTER);
        infoLabel.setForeground(Color.GRAY);
        infoLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        mainPanel.add(infoLabel, BorderLayout.SOUTH);
        
        add(mainPanel);
        
        // Action listeners
        btnGenerateCard.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                generateCardNumber();
            }
        });
        
        btnSave.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                saveCard();
            }
        });
        
        btnUpdate.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                updateCard();
            }
        });
        
        btnDelete.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                deleteCard();
            }
        });
        
        btnViewCards.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                viewAllCards();
            }
        });
        
        btnClear.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                clearForm();
            }
        });
        
        // Auto-fill expiry date
        autoFillExpiryDate();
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
    
    private void loadAccountsComboBox() {
        String sql = "SELECT AccountID, AccountNumber, AccountType, Balance FROM Account WHERE Status = 'Active' ORDER BY AccountNumber";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            cmbAccounts.removeAllItems();
            cmbAccounts.addItem("-- Select Account --");
            
            while (rs.next()) {
                String displayText = rs.getString("AccountNumber") + " (" + rs.getString("AccountType") + 
                                   " - $" + rs.getDouble("Balance") + ")";
                cmbAccounts.addItem(displayText);
            }
            
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading accounts: " + ex.getMessage());
        }
    }
    
    private void generateCardNumber() {
        // Generate a random 16-digit card number
        StringBuilder cardNumber = new StringBuilder();
        for (int i = 0; i < 16; i++) {
            if (i > 0 && i % 4 == 0) {
                cardNumber.append(" ");
            }
            cardNumber.append((int)(Math.random() * 10));
        }
        txtCardNumber.setText(cardNumber.toString());
        
        // Generate random CVV
        txtCVV.setText(String.format("%03d", (int)(Math.random() * 1000)));
    }
    
    private void autoFillExpiryDate() {
        Calendar cal = Calendar.getInstance();
        // Set expiry to 3 years from now
        cal.add(Calendar.YEAR, 3);
        txtExpiryMonth.setText(String.format("%02d", cal.get(Calendar.MONTH) + 1));
        txtExpiryYear.setText(String.valueOf(cal.get(Calendar.YEAR)));
    }
    
    private void saveCard() {
        if (!validateCardForm()) return;
        
        String accountNumber = extractAccountNumber((String) cmbAccounts.getSelectedItem());
        if (accountNumber == null) return;
        
        String sql = "INSERT INTO Card (AccountID, CardNumber, CardType, ExpiryDate, CVV, Status, IssuedDate, DailyLimit) " +
                    "VALUES ((SELECT AccountID FROM Account WHERE AccountNumber = ?), ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            // Create expiry date
            String expiryDate = txtExpiryYear.getText().trim() + "-" + txtExpiryMonth.getText().trim() + "-01";
            
            stmt.setString(1, accountNumber);
            stmt.setString(2, txtCardNumber.getText().replace(" ", ""));
            stmt.setString(3, (String) cmbCardType.getSelectedItem());
            stmt.setString(4, expiryDate);
            stmt.setString(5, txtCVV.getText().trim());
            stmt.setString(6, (String) cmbStatus.getSelectedItem());
            stmt.setDate(7, new Date(System.currentTimeMillis()));
            stmt.setDouble(8, 50000.00); // Default daily limit
            
            int rows = stmt.executeUpdate();
            if (rows > 0) {
                JOptionPane.showMessageDialog(this,
                    "✅ Card issued successfully!\n\n" +
                    "Card Number: " + txtCardNumber.getText() + "\n" +
                    "Type: " + cmbCardType.getSelectedItem() + "\n" +
                    "Expiry: " + txtExpiryMonth.getText() + "/" + txtExpiryYear.getText() + "\n" +
                    "Status: " + cmbStatus.getSelectedItem(),
                    "Success", JOptionPane.INFORMATION_MESSAGE);
                clearForm();
                loadAccountsComboBox();
            }
            
        } catch (SQLException ex) {
            if (ex.getMessage().contains("Duplicate entry")) {
                JOptionPane.showMessageDialog(this,
                    "❌ Card number already exists! Please generate a new card number.",
                    "Error", JOptionPane.ERROR_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this,
                    "❌ Error issuing card: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void updateCard() {
        // For simplicity, we'll focus on creating new cards
        // Update functionality can be added later
        JOptionPane.showMessageDialog(this,
            "Update functionality coming soon!\n" +
            "For now, please create new cards or use database directly.",
            "Info", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void deleteCard() {
        String cardNumber = JOptionPane.showInputDialog(this, 
            "Enter Card Number to delete:", "Delete Card", JOptionPane.QUESTION_MESSAGE);
        
        if (cardNumber == null || cardNumber.trim().isEmpty()) return;
        
        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to delete card:\n" + cardNumber + "\n" +
            "This action cannot be undone!",
            "Confirm Deletion", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        
        if (confirm != JOptionPane.YES_OPTION) return;
        
        String sql = "DELETE FROM Card WHERE CardNumber = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, cardNumber.replace(" ", ""));
            int rows = stmt.executeUpdate();
            
            if (rows > 0) {
                JOptionPane.showMessageDialog(this,
                    "✅ Card deleted successfully!",
                    "Success", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this,
                    "❌ Card not found!",
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
            
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                "❌ Error deleting card: " + ex.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void viewAllCards() {
        String sql = "SELECT c.*, a.AccountNumber, ah.FullName " +
                    "FROM Card c " +
                    "JOIN Account a ON c.AccountID = a.AccountID " +
                    "JOIN AccountHolder ah ON a.AccountHolderID = ah.AccountHolderID " +
                    "ORDER BY c.IssuedDate DESC";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            StringBuilder cards = new StringBuilder("All Cards:\n\n");
            while (rs.next()) {
                // Format card number with spaces
                String cardNumber = rs.getString("CardNumber");
                String formattedCard = formatCardNumber(cardNumber);
                
                cards.append("Card: ").append(formattedCard)
                    .append(" | Type: ").append(rs.getString("CardType"))
                    .append("\nAccount: ").append(rs.getString("AccountNumber"))
                    .append(" | Holder: ").append(rs.getString("FullName"))
                    .append("\nExpiry: ").append(rs.getDate("ExpiryDate"))
                    .append(" | CVV: ").append(rs.getString("CVV"))
                    .append("\nStatus: ").append(rs.getString("Status"))
                    .append(" | Issued: ").append(rs.getDate("IssuedDate"))
                    .append("\nDaily Limit: $").append(rs.getDouble("DailyLimit"))
                    .append("\n────────────────────────────\n");
            }
            
            if (cards.length() == "All Cards:\n\n".length()) {
                cards.append("No cards found in the system.");
            }
            
            JTextArea textArea = new JTextArea(cards.toString());
            textArea.setEditable(false);
            JScrollPane scrollPane = new JScrollPane(textArea);
            scrollPane.setPreferredSize(new Dimension(600, 400));
            
            JOptionPane.showMessageDialog(this, scrollPane, "All Cards", JOptionPane.INFORMATION_MESSAGE);
            
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading cards: " + ex.getMessage());
        }
    }
    
    private String formatCardNumber(String cardNumber) {
        if (cardNumber == null || cardNumber.length() != 16) return cardNumber;
        return cardNumber.substring(0, 4) + " " + cardNumber.substring(4, 8) + " " + 
               cardNumber.substring(8, 12) + " " + cardNumber.substring(12, 16);
    }
    
    private String extractAccountNumber(String selection) {
        if (selection == null || selection.equals("-- Select Account --")) {
            JOptionPane.showMessageDialog(this, "Please select an account");
            return null;
        }
        // Extract account number from format: "ACC123 (Savings - $1000.0)"
        return selection.split(" ")[0];
    }
    
    private boolean validateCardForm() {
        if (cmbAccounts.getSelectedIndex() == 0) {
            JOptionPane.showMessageDialog(this, "Please select an account");
            return false;
        }
        if (txtCardNumber.getText().replace(" ", "").length() != 16) {
            JOptionPane.showMessageDialog(this, "Card number must be 16 digits");
            return false;
        }
        if (!txtCardNumber.getText().replace(" ", "").matches("\\d+")) {
            JOptionPane.showMessageDialog(this, "Card number must contain only digits");
            return false;
        }
        if (txtCVV.getText().length() != 3 || !txtCVV.getText().matches("\\d+")) {
            JOptionPane.showMessageDialog(this, "CVV must be 3 digits");
            return false;
        }
        try {
            int month = Integer.parseInt(txtExpiryMonth.getText());
            int year = Integer.parseInt(txtExpiryYear.getText());
            if (month < 1 || month > 12) {
                JOptionPane.showMessageDialog(this, "Expiry month must be between 1-12");
                return false;
            }
            if (year < Calendar.getInstance().get(Calendar.YEAR)) {
                JOptionPane.showMessageDialog(this, "Expiry year cannot be in the past");
                return false;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter valid expiry date numbers");
            return false;
        }
        return true;
    }
    
    private void clearForm() {
        txtCardNumber.setText("");
        txtCVV.setText("");
        cmbAccounts.setSelectedIndex(0);
        cmbCardType.setSelectedIndex(0);
        cmbStatus.setSelectedIndex(0);
        autoFillExpiryDate();
    }
}