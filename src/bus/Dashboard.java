package bus;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class Dashboard extends JFrame {
    
    public Dashboard() {
        JFrame f1 = new JFrame("Dashboard - Bus Reservation System");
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
        
        JLabel titleLabel = new JLabel("BUS RESERVATION SYTEM");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setBounds(180, 20, 350, 40);
        headerPanel.add(titleLabel);
        backgroundPanel.add(headerPanel);

        JPanel contentPanel = new JPanel();
        contentPanel.setBounds(140, 120, 400, 400);
        contentPanel.setBackground(new Color(255, 255, 255, 230)); // Semi-transparent white
        contentPanel.setLayout(null);
        contentPanel.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200, 150), 1));

        JLabel welcomeLabel = new JLabel("Welcome!");
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 18));
        welcomeLabel.setBounds(150, 30, 200, 30);
        welcomeLabel.setForeground(new Color(70, 130, 180));
        contentPanel.add(welcomeLabel);

        JButton b1 = createButton("Book Bus", 50, 80);
        JButton b2 = createButton("View Ticket", 50, 140);
        JButton b3 = createButton("Cancellation", 50, 200);
        JButton b4 = createButton("Logout", 50, 260);
        
        b1.setBackground(new Color(70, 130, 180));
        b2.setBackground(new Color(70, 130, 180));
        b3.setBackground(new Color(70, 130, 180));
        b4.setBackground(new Color(220, 80, 80)); 
        
        contentPanel.add(b1);
        contentPanel.add(b2);
        contentPanel.add(b3);
        contentPanel.add(b4);

        b1.addActionListener(e -> {
            f1.dispose();
            new BusDetails();
        });
        
        b2.addActionListener(e -> {
            f1.dispose();
            new ViewTicket();
        });
        
        b3.addActionListener(e -> {
            f1.dispose();
            new Cancellation();
        });
        
        b4.addActionListener(e -> {
            new Logout(f1);
        });

        backgroundPanel.add(contentPanel);
        f1.setVisible(true);
    }

    private JButton createButton(String text, int x, int y) {
        JButton button = new JButton(text);
        button.setBounds(x, y, 300, 40);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        return button;
    }

    public static void main(String[] args) {
        new Dashboard();
    }
}