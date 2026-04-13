package bus;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class login extends JFrame implements ActionListener {

    private JTextField emailField;
    private JPasswordField passwordField;
    private JButton loginButton, signupButton;

    public login() {
        JFrame f1 = new JFrame("Login - Bus Reservation System");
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
                    g2d.drawImage(img, 0, 0, getWidth(), getHeight(), this);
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
        titleLabel.setBounds(180, 20, 350, 40);
        headerPanel.add(titleLabel);
        backgroundPanel.add(headerPanel);

        JPanel formPanel = new JPanel();
        formPanel.setBounds(150, 120, 400, 400);
        formPanel.setBackground(new Color(255, 255, 255, 230)); // Semi-transparent white
        formPanel.setLayout(null);
        formPanel.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200, 150), 1));

        JLabel l1 = new JLabel("Email Address:");
        l1.setBounds(50, 40, 300, 25);
        l1.setFont(new Font("Arial", Font.PLAIN, 14));
        formPanel.add(l1);
        
        emailField = new JTextField();
        emailField.setBounds(50, 65, 300, 35);
        emailField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        formPanel.add(emailField);

        JLabel l2 = new JLabel("Password:");
        l2.setBounds(50, 120, 300, 25);
        l2.setFont(new Font("Arial", Font.PLAIN, 14));
        formPanel.add(l2);
        
        passwordField = new JPasswordField();
        passwordField.setBounds(50, 145, 300, 35);
        passwordField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        formPanel.add(passwordField);

        loginButton = new JButton("LOGIN");
        loginButton.setBounds(50, 210, 300, 40);
        loginButton.setBackground(new Color(70, 130, 180));
        loginButton.setForeground(Color.WHITE);
        loginButton.setFont(new Font("Arial", Font.BOLD, 14));
        loginButton.setBorderPainted(false);
        loginButton.setFocusPainted(false);
        loginButton.addActionListener(this);
        formPanel.add(loginButton);

        JLabel forgotPassword = new JLabel("Forgot Password?");
        forgotPassword.setBounds(150, 260, 150, 20);
        forgotPassword.setForeground(new Color(70, 130, 180));
        forgotPassword.setFont(new Font("Arial", Font.PLAIN, 12));
        forgotPassword.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        forgotPassword.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                JOptionPane.showMessageDialog(f1, 
                    "Please contact admin to reset your password", 
                    "Password Help", 
                    JOptionPane.INFORMATION_MESSAGE);
            }
        });
        formPanel.add(forgotPassword);

        JLabel divider = new JLabel("or");
        divider.setBounds(185, 290, 30, 20);
        divider.setForeground(new Color(150, 150, 150));
        divider.setHorizontalAlignment(SwingConstants.CENTER);
        formPanel.add(divider);

        signupButton = new JButton("CREATE NEW ACCOUNT");
        signupButton.setBounds(50, 320, 300, 40);
        signupButton.setBackground(new Color(255, 255, 255, 200)); // Semi-transparent
        signupButton.setForeground(new Color(70, 130, 180));
        signupButton.setFont(new Font("Arial", Font.BOLD, 14));
        signupButton.setBorder(BorderFactory.createLineBorder(new Color(70, 130, 180)));
        signupButton.setFocusPainted(false);
        signupButton.addActionListener(e -> {
            f1.dispose();
            new signup();
        });
        formPanel.add(signupButton);

        backgroundPanel.add(formPanel);
        f1.setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();

        if (email.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(null, 
                "Please fill in all fields", 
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

        if (isValidLogin(email, password)) {
            JOptionPane.showMessageDialog(null,
                "Login successful! Welcome back.",
                "Success",
                JOptionPane.INFORMATION_MESSAGE);
            dispose();
            new Dashboard();
        } else {
            JOptionPane.showMessageDialog(null,
                "Invalid email or password. Please try again.",
                "Login Failed",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private boolean isValidLogin(String email, String password) {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement stmt = connection.prepareStatement(
                 "SELECT uid, uname FROM user WHERE email = ? AND password = ?")) {
            
            stmt.setString(1, email);
            stmt.setString(2, password);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    UserSession.createSession(
                        rs.getInt("uid"),
                        rs.getString("uname"),
                        email
                    );
                    return true;
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return false;
    }

    public static void main(String[] args) {
        new login();
    }
}