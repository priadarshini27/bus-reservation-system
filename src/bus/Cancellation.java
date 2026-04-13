package bus;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class Cancellation extends JFrame {
    public Cancellation() {
        JFrame cancelFrame = new JFrame("Cancel Ticket - Bus Reservation System");
        cancelFrame.setSize(700, 600);
        cancelFrame.setLayout(null);
        cancelFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        cancelFrame.getContentPane().setBackground(new Color(240, 240, 240));

        JPanel headerPanel = new JPanel();
        headerPanel.setBounds(0, 0, 700, 80);
        headerPanel.setBackground(new Color(70, 130, 180));
        headerPanel.setLayout(null);
        
        JLabel titleLabel = new JLabel("Ticket Cancellation");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setBounds(200, 20, 300, 40);
        headerPanel.add(titleLabel);
        cancelFrame.add(headerPanel);

        JPanel formPanel = new JPanel();
        formPanel.setBounds(150, 120, 400, 300);
        formPanel.setBackground(Color.WHITE);
        formPanel.setLayout(null);
        formPanel.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200), 1));

        JLabel label = new JLabel("Enter Ticket ID:");
        label.setBounds(50, 50, 150, 25);
        label.setFont(new Font("Arial", Font.PLAIN, 14));
        formPanel.add(label);

        JTextField ticketField = new JTextField();
        ticketField.setBounds(50, 75, 300, 35);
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
            cancelFrame.dispose();
            new Dashboard();
        });

        JButton cancelButton = new JButton("CANCEL");
        cancelButton.setFont(new Font("Arial", Font.BOLD, 14));
        cancelButton.setForeground(Color.WHITE);
        cancelButton.setBackground(new Color(220, 80, 80)); 
        cancelButton.setBorderPainted(false);
        cancelButton.setFocusPainted(false);
        cancelButton.addActionListener(e -> {
            String ticketId = ticketField.getText().trim();
            
            if (ticketId.isEmpty()) {
                JOptionPane.showMessageDialog(cancelFrame, 
                    "Please enter a Ticket ID", 
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
                return;
            }

            int result = JOptionPane.showConfirmDialog(
                cancelFrame,
                "Are you sure you want to cancel Ticket ID: " + ticketId + " ?",
                "Confirm Cancellation",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
            );

            if (result == JOptionPane.YES_OPTION) {
                handleCancellation(cancelFrame, ticketId);
            }
        });

        buttonPanel.add(backButton);
        buttonPanel.add(cancelButton);
        formPanel.add(buttonPanel);

        cancelFrame.add(formPanel);
        cancelFrame.setVisible(true);
    }

    private void handleCancellation(JFrame parent, String ticketId) {
        if (ticketId.isEmpty()) {
            showError(parent, "Please enter a Ticket ID");
            return;
        }

        try {
            int passengerId = Integer.parseInt(ticketId);
            processCancellation(parent, passengerId);
        } catch (NumberFormatException ex) {
            showError(parent, "Please enter a valid numeric Ticket ID");
        }
    }

    private void processCancellation(JFrame parent, int passengerId) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);

            Object[] bookingDetails = verifyAndGetBooking(conn, passengerId);
            if (bookingDetails == null) {
                showError(parent, "Ticket not found or doesn't belong to you");
                return;
            }

            int busId = (int) bookingDetails[0];
            String status = (String) bookingDetails[1];
            
            if ("Cancelled".equals(status)) {
                showError(parent, "Ticket is already cancelled");
                return;
            }

            cancelBooking(conn, passengerId, busId);
            conn.commit();
            showSuccess(parent, passengerId, busId);

        } catch (SQLException ex) {
            showDatabaseError(parent, ex);
        }
    }

    private Object[] verifyAndGetBooking(Connection conn, int passengerId) throws SQLException {
        String sql = "SELECT bid, booking_status FROM booking WHERE tid = ? AND uid = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, passengerId);
            stmt.setInt(2, UserSession.getUid());
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? new Object[]{rs.getInt("bid"), rs.getString("booking_status")} : null;
            }
        }
    }

    private void cancelBooking(Connection conn, int passengerId, int busId) throws SQLException {
        String updateBooking = "UPDATE booking SET booking_status = 'Cancelled' WHERE tid = ?";
        try (PreparedStatement stmt = conn.prepareStatement(updateBooking)) {
            stmt.setInt(1, passengerId);
            if (stmt.executeUpdate() == 0) {
                throw new SQLException("No booking found to cancel");
            }
        }

        String updateBus = "UPDATE bus SET availability = availability + 1 WHERE bid = ?";
        try (PreparedStatement stmt = conn.prepareStatement(updateBus)) {
            stmt.setInt(1, busId);
            stmt.executeUpdate();
        }
    }

    private void showSuccess(JFrame parent, int passengerId, int busId) {
        String message = String.format(
            "<html><div style='text-align: center;'><b style='color: #4682B4;'>TICKET CANCELLED SUCCESSFULLY</b><br><br>" +
            "Ticket ID: %d<br>" +
            "Bus ID: %d<br>" +
            "Seat has been released</div></html>",
            passengerId, busId
        );
        
        JOptionPane.showMessageDialog(parent, message, "Cancellation Complete", 
            JOptionPane.INFORMATION_MESSAGE);
        parent.dispose();
        new Dashboard();
    }

    private void showError(JFrame parent, String message) {
        JOptionPane.showMessageDialog(parent, 
            "<html><div style='text-align: center;'>" + message + "</div></html>", 
            "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void showDatabaseError(JFrame parent, SQLException ex) {
        JOptionPane.showMessageDialog(parent,
            "<html><div style='text-align: center;'>Database error:<br>" + ex.getMessage() + "</div></html>",
            "Cancellation Failed", JOptionPane.ERROR_MESSAGE);
    }
}