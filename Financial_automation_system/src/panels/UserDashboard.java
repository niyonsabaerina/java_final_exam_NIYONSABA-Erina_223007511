package panels;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.*;

import form.AccountForm;
import form.BranchForm;
import form.BranchInfo;
import form.CardForm;
import form.LoanForm;
import form.TransactionForm;

public class UserDashboard extends JFrame {

	public UserDashboard(String fullName) {
        setTitle("User dashboard - Finance System");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                Color color1 = new Color(240, 248, 255); // Light blue
                Color color2 = new Color(230, 240, 250); // Lighter blue
                GradientPaint gp = new GradientPaint(0, 0, color1, 0, getHeight(), color2);
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // HEADER
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        
        JLabel welcomeLabel = new JLabel("Welcome, " + fullName, JLabel.LEFT);
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        welcomeLabel.setForeground(new Color(25, 25, 112)); // Dark blue
        
        JLabel roleLabel = new JLabel("user managment", JLabel.RIGHT);
        roleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        roleLabel.setForeground(new Color(70, 130, 180)); // Steel blue
        
        headerPanel.add(welcomeLabel, BorderLayout.WEST);
        headerPanel.add(roleLabel, BorderLayout.EAST);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 30, 0));
        
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        
        // CENTER - DASHBOARD CARDS
        JPanel centerPanel = new JPanel(new GridLayout(2, 3, 20, 20));
        centerPanel.setOpaque(false);
        centerPanel.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));
        
        // Create dashboard cards
        centerPanel.add(createDashboardCard("Manage Accounts", "Create and manage bank accounts", 
            new Color(70, 130, 180), "Accounts"));
        
        centerPanel.add(createDashboardCard("Process Transactions", "Deposit and withdraw funds", 
            new Color(46, 139, 87), "Transactions"));
        
        //centerPanel.add(createDashboardCard("Manage Loans", "Process loan applications", 
          //  new Color(147, 112, 219), "Loans"));
        
        centerPanel.add(createDashboardCard("Branch Info", "Manage branch information", 
            new Color(210, 105, 30), "Branches"));
        
        //centerPanel.add(createDashboardCard("Card Management", "Issue and manage cards", 
            //new Color(178, 34, 34), "Cards"));
        
        //centerPanel.add(createDashboardCard("View Reports", "View system reports and analytics", 
            //new Color(47, 79, 79), "Reports"));
        
        mainPanel.add(centerPanel, BorderLayout.CENTER);
        
        // FOOTER - LOGOUT BUTTON
        JPanel footerPanel = new JPanel();
        footerPanel.setOpaque(false);
        
        JButton btnLogout = createLogoutButton("Logout");
        footerPanel.add(btnLogout);
        footerPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));
        
        mainPanel.add(footerPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
        
        // ACTION LISTENERS
        btnLogout.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                int confirm = JOptionPane.showConfirmDialog(UserDashboard.this, 
                    "Are you sure you want to logout?", "Logout Confirmation", 
                    JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
                if (confirm == JOptionPane.YES_OPTION) {
                    dispose();
                    new LoginPanel();
                }
            }
        });
        
        setVisible(true);
    }
    
    private JPanel createDashboardCard(String title, String description, Color color, final String action) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(color.darker(), 1),
            BorderFactory.createEmptyBorder(20, 15, 20, 15)
        ));
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Title
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titleLabel.setForeground(color.darker());
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // Description
        JLabel descLabel = new JLabel("<html><center>" + description + "</center></html>");
        descLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        descLabel.setForeground(Color.DARK_GRAY);
        descLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // Button
        JButton actionButton = new JButton("Open");
        actionButton.setBackground(color);
        actionButton.setForeground(Color.WHITE);
        actionButton.setFont(new Font("Segoe UI", Font.BOLD, 12));
        actionButton.setFocusPainted(false);
        actionButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        actionButton.setMaximumSize(new Dimension(120, 30));
        
        // Add components to card
        card.add(titleLabel);
        card.add(Box.createRigidArea(new Dimension(0, 10)));
        card.add(descLabel);
        card.add(Box.createRigidArea(new Dimension(0, 15)));
        card.add(actionButton);
        
        // Add click listener to entire card
        card.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                handleCardClick(action);
            }
        });
        
        // Add button listener
        actionButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                handleCardClick(action);
            }
        });
        
        return card;
    }
    
    private void handleCardClick(String action) {
        switch (action) {
            case "Accounts":
                new AccountForm();
                break;
            case "Transactions":
                new TransactionForm();
                break;
            //case "Loans":
               // new LoanForm();
                //break;
            case "Branches":
                new BranchInfo();
                break;
            //case "Cards":
                //new CardForm();
                //break;
            //case "Reports":
                //new ReportsPanel();
                //break;
        }
    }
    
    private JButton createLogoutButton(String text) {
        final JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setBackground(new Color(220, 53, 69));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(10, 25, 10, 25));
        
        // Hover effect
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(200, 35, 51));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(220, 53, 69));
            }
        });
        
        return button;
    }
    
    private void showMessage(String title, String message) {
        JOptionPane.showMessageDialog(this, message, title, JOptionPane.INFORMATION_MESSAGE);
    }
}