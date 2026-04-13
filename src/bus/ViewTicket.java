package bus;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.text.SimpleDateFormat;

public class ViewTicket extends JFrame {
    public ViewTicket() {
        JFrame viewFrame = new JFrame("View Ticket - Bus Reservation System");
        viewFrame.setSize(700, 600);
        viewFrame.setLayout(null);
        viewFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        viewFrame.getContentPane().setBackground(new Color(240, 240, 240));

        JPanel headerPanel = new JPanel();
        headerPanel.setBounds(0, 0, 700, 80);
        headerPanel.setBackground(new Color(70, 130, 180));
        headerPanel.setLayout(null);
        
        JLabel titleLabel = new JLabel("View Ticket");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setBounds(250, 20, 200, 40);
        headerPanel.add(titleLabel);
        viewFrame.add(headerPanel);

        JPanel formPanel = new JPanel();
        formPanel.setBounds(150, 120, 400, 260);
        formPanel.setBackground(Color.WHITE);
        formPanel.setLayout(null);
        formPanel.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200), 1));

        JLabel label = new JLabel("Enter Ticket ID:");
        label.setBounds(50, 50, 150, 25);
        label.setFont(new Font("Arial", Font.PLAIN, 14));
        formPanel.add(label);

        JTextField ticketField = new JTextField();
        ticketField.setBounds(50, 85, 300, 35);
        ticketField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        formPanel.add(ticketField);

        JPanel buttonPanel = new JPanel();
        buttonPanel.setBounds(50, 150, 300, 40);
        buttonPanel.setLayout(new GridLayout(1, 2, 20, 0));
        buttonPanel.setOpaque(false);

        JButton backButton = new JButton("BACK");
        backButton.setFont(new Font("Arial", Font.BOLD, 14));
        backButton.setForeground(new Color(70, 130, 180));
        backButton.setBackground(Color.WHITE);
        backButton.setBorder(BorderFactory.createLineBorder(new Color(70, 130, 180)));
        backButton.setFocusPainted(false);
        backButton.addActionListener(e -> {
            viewFrame.dispose();
            new Dashboard();
        });

        JButton viewButton = new JButton("VIEW");
        viewButton.setFont(new Font("Arial", Font.BOLD, 14));
        viewButton.setForeground(Color.WHITE);
        viewButton.setBackground(new Color(70, 130, 180));
        viewButton.setBorderPainted(false);
        viewButton.setFocusPainted(false);
        viewButton.addActionListener(e -> {
            String ticketId = ticketField.getText().trim();
            if (!ticketId.isEmpty()) {
                try {
                    int passengerId = Integer.parseInt(ticketId);
                    showTicketDetails(viewFrame, passengerId);
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(viewFrame, 
                        "Please enter a valid numeric Ticket ID", 
                        "Error", JOptionPane.ERROR_MESSAGE);
                }
            } else {
                JOptionPane.showMessageDialog(viewFrame, 
                    "Please enter a Ticket ID", 
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        buttonPanel.add(backButton);
        buttonPanel.add(viewButton);
        formPanel.add(buttonPanel);

        viewFrame.add(formPanel);
        viewFrame.setVisible(true);
    }

    private void showTicketDetails(JFrame parent, int passengerId) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT p.pname, p.age, p.gender, " +
                         "b.source, b.destination, b.departure_time, " +
                         "bk.travel_date, bk.price, bk.seat_no, bk.booking_date, " +
                         "bk.booking_status " +  
                         "FROM passenger p " +
                         "JOIN booking bk ON p.tid = bk.tid " +
                         "JOIN bus b ON bk.bid = b.bid " +
                         "WHERE p.tid = ?";
            
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, passengerId);
                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        SimpleDateFormat dateFormat = new SimpleDateFormat("EEE, MMM d, yyyy");
                        SimpleDateFormat timeFormat = new SimpleDateFormat("h:mm a");
                        SimpleDateFormat bookingDateFormat = new SimpleDateFormat("MMM d, yyyy h:mm a");
                        
                        String bookingStatus = rs.getString("booking_status");
                        
                        String ticketInfo = String.format(
                            "=== TICKET DETAILS ===\n\n" +
                            "Passenger: %s (%d, %s)\n" +
                            "Journey: %s to %s\n" +
                            "Travel Date: %s\n" +
                            "Departure Time: %s\n" +
                            "Seat Number: %d\n" +
                            "Ticket Price: ₹%.2f\n" +
                            "Booking Date: %s\n\n" +
                            "Ticket ID: %d\n\n" +
                            "Status: %s",  
                            rs.getString("pname"),
                            rs.getInt("age"),
                            rs.getString("gender"),
                            rs.getString("source"),
                            rs.getString("destination"),
                            dateFormat.format(rs.getDate("travel_date")),
                            timeFormat.format(rs.getTime("departure_time")),
                            rs.getInt("seat_no"),
                            rs.getDouble("price"),
                            bookingDateFormat.format(rs.getTimestamp("booking_date")),
                            passengerId,
                            bookingStatus  
                        );
                        
                        int messageType = "Cancelled".equals(bookingStatus) ? 
                            JOptionPane.WARNING_MESSAGE : JOptionPane.INFORMATION_MESSAGE;
                        
                        JOptionPane.showMessageDialog(parent, ticketInfo, 
                            "Ticket Details", messageType);
                    } else {
                        JOptionPane.showMessageDialog(parent, 
                            "Ticket not found with ID: " + passengerId, 
                            "Not Found", JOptionPane.WARNING_MESSAGE);
                    }
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(parent, 
                "Error retrieving ticket details from database", 
                "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}