package bus;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class signup extends JFrame implements ActionListener {
    private JTextField nameField, emailField, phoneField;
    private JPasswordField passwordField;
    private JButton signUpButton, loginButton;

    public signup() {
        JFrame f1 = new JFrame("Sign Up - Bus Reservation System");
        f1.setSize(700, 600);
        f1.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        f1.setLayout(new BorderLayout());
        f1.getContentPane().setBackground(new Color(240, 240, 240));

        // Create a panel with bus image background
        JPanel backgroundPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                // Load and draw the bus image (scaled and semi-transparent)
                ImageIcon icon = new ImageIcon(getClass().getResource("/bus/bus_background.jpg"));
                if (icon.getImage() == null) {
                    // If image not found, use a fallback color
                    g.setColor(new Color(240, 240, 240));
                    g.fillRect(0, 0, getWidth(), getHeight());
                } else {
                    // Draw the image semi-transparent
                    Graphics2D g2d = (Graphics2D) g.create();
                    g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.1f));
                    Image img = icon.getImage();
                    // Scale image to fit the window
                    int imgWidth = img.getWidth(null);
                    int imgHeight = img.getHeight(null);
                    float scale = Math.min((float)f1.getWidth()/imgWidth, (float)f1.getHeight()/imgHeight);
                    g2d.drawImage(img, 0, 0, (int)(imgWidth*scale), (int)(imgHeight*scale), null);
                    g2d.dispose();
                }
            }
        };
        backgroundPanel.setLayout(null);
        f1.add(backgroundPanel);

        JPanel headerPanel = new JPanel();
        headerPanel.setBounds(0, 0, 700, 80);
        headerPanel.setBackground(new Color(70, 130, 180));
        headerPanel.setLayout(null);
        
        JLabel titleLabel = new JLabel("BUS RESERVATION SYSTEM");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setBounds(190, 20, 350, 40);
        headerPanel.add(titleLabel);
        backgroundPanel.add(headerPanel);

        JPanel formPanel = new JPanel();
        formPanel.setBounds(150, 100, 400, 450);
        formPanel.setBackground(new Color(255, 255, 255, 230)); // Semi-transparent white
        formPanel.setLayout(null);
        formPanel.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200, 150), 1));

        JLabel l1 = new JLabel("Full Name:");
        l1.setBounds(50, 30, 100, 25);
        l1.setFont(new Font("Arial", Font.PLAIN, 14));
        formPanel.add(l1);
        
        nameField = new JTextField();
        nameField.setBounds(50, 55, 300, 30);
        nameField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
        formPanel.add(nameField);

        JLabel l2 = new JLabel("Email:");
        l2.setBounds(50, 95, 100, 25);
        l2.setFont(new Font("Arial", Font.PLAIN, 14));
        formPanel.add(l2);
        
        emailField = new JTextField();
        emailField.setBounds(50, 120, 300, 30);
        emailField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
        formPanel.add(emailField);

        JLabel l3 = new JLabel("Phone Number:");
        l3.setBounds(50, 160, 100, 25);
        l3.setFont(new Font("Arial", Font.PLAIN, 14));
        formPanel.add(l3);
        
        phoneField = new JTextField();
        phoneField.setBounds(50, 185, 300, 30);
        phoneField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
        formPanel.add(phoneField);

        JLabel l4 = new JLabel("Password:");
        l4.setBounds(50, 225, 100, 25);
        l4.setFont(new Font("Arial", Font.PLAIN, 14));
        formPanel.add(l4);
        
        passwordField = new JPasswordField();
        passwordField.setBounds(50, 250, 300, 30);
        passwordField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
        formPanel.add(passwordField);

        signUpButton = new JButton("Sign Up");
        signUpButton.setBounds(50, 300, 300, 35);
        signUpButton.setBackground(new Color(70, 130, 180));
        signUpButton.setForeground(Color.WHITE);
        signUpButton.setFont(new Font("Arial", Font.BOLD, 14));
        signUpButton.setBorderPainted(false);
        signUpButton.setFocusPainted(false);
        signUpButton.addActionListener(this);
        formPanel.add(signUpButton);

        JLabel divider = new JLabel("or");
        divider.setBounds(180, 345, 40, 20);
        divider.setForeground(new Color(150, 150, 150));
        divider.setHorizontalAlignment(SwingConstants.CENTER);
        formPanel.add(divider);

        loginButton = new JButton("Already have an account? Login");
        loginButton.setBounds(50, 370, 300, 35);
        loginButton.setBackground(new Color(255, 255, 255, 200)); // Semi-transparent
        loginButton.setForeground(new Color(70, 130, 180));
        loginButton.setFont(new Font("Arial", Font.PLAIN, 14));
        loginButton.setBorder(BorderFactory.createLineBorder(new Color(70, 130, 180)));
        loginButton.setFocusPainted(false);
        loginButton.addActionListener(e -> {
            f1.dispose();
            new login();
        });
        formPanel.add(loginButton);

        backgroundPanel.add(formPanel);
        f1.setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();

        if (name.isEmpty() || email.isEmpty() || phone.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(null, 
                "All fields are required!", 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (!email.matches("^[\\w-\\.]+@([\\w-]+\\.)+[\\w-]{2,4}$")) {
            JOptionPane.showMessageDialog(null,
                "Please enter a valid email address",
                "Invalid Email",
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!phone.matches("\\d{10}")) {
            JOptionPane.showMessageDialog(null,
                "Please enter a 10-digit phone number",
                "Invalid Phone",
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (password.length() < 6) {
            JOptionPane.showMessageDialog(null,
                "Password must be at least 6 characters",
                "Weak Password",
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (insertUser(name, email, phone, password)) {
            JOptionPane.showMessageDialog(null,
                "Account created successfully!",
                "Success",
                JOptionPane.INFORMATION_MESSAGE);
            dispose();
            new login();
        } else {
            JOptionPane.showMessageDialog(null,
                "Failed to create account. Email may already exist.",
                "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private boolean insertUser(String name, String email, String phone, String password) {
        try (Connection connection = DatabaseConnection.getConnection()) {
            String query = "INSERT INTO user (uname, email, phone, password) VALUES (?, ?, ?, ?)";
            try (PreparedStatement stmt = connection.prepareStatement(query)) {
                stmt.setString(1, name);
                stmt.setString(2, email);
                stmt.setString(3, phone);
                stmt.setString(4, password);
                return stmt.executeUpdate() > 0;
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            return false;
        }
    }

    public static void main(String[] args) {
        new signup();
    }
}