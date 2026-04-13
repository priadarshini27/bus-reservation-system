package bus;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Random;

public class PassengerDetails extends JFrame {
    private int busId;
    private Date travelDate;
    private double price;
    private String source;
    private String destination;
    private JTextField nameField, ageField, contactField;
    private JComboBox<String> genderBox;
    
    public PassengerDetails(int busId, Date travelDate, double price, String source, String destination) {
        this.busId = busId;
        this.travelDate = travelDate;
        this.price = price;
        this.source = source;
        this.destination = destination;
        
        JFrame f1 = new JFrame("Passenger Details - Bus Reservation System");
        f1.setSize(700, 600);
        f1.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        f1.setLayout(null);
        f1.getContentPane().setBackground(new Color(240, 240, 240));

        JPanel headerPanel = new JPanel();
        headerPanel.setBounds(0, 0, 700, 80);
        headerPanel.setBackground(new Color(70, 130, 180));
        headerPanel.setLayout(null);
        
        JLabel titleLabel = new JLabel("Passenger Details");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setBounds(230, 20, 250, 40);
        headerPanel.add(titleLabel);
        f1.add(headerPanel);

        JPanel formPanel = new JPanel();
        formPanel.setBounds(150, 120, 400, 400);
        formPanel.setBackground(Color.WHITE);
        formPanel.setLayout(null);
        formPanel.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200), 1));

        JLabel journeyLabel = new JLabel(String.format("%s → %s | %s", 
            source, destination, new SimpleDateFormat("dd MMM yyyy").format(travelDate)));
        journeyLabel.setFont(new Font("Arial", Font.BOLD, 14));
        journeyLabel.setForeground(new Color(70, 130, 180));
        journeyLabel.setBounds(60, 20, 300, 25);
        formPanel.add(journeyLabel);

        addFormField(formPanel, "Full Name:", 50, 60, nameField = new JTextField());

        addFormField(formPanel, "Age:", 50, 120, ageField = new JTextField());

        JLabel genderLabel = new JLabel("Gender:");
        genderLabel.setBounds(50, 180, 100, 25);
        genderLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        formPanel.add(genderLabel);
        
        String[] genders = {"Male", "Female", "Other"};
        genderBox = new JComboBox<>(genders);
        genderBox.setBounds(50, 205, 300, 35);
        genderBox.setBackground(Color.WHITE);
        genderBox.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            BorderFactory.createEmptyBorder(0, 10, 0, 10)
        ));
        formPanel.add(genderBox);

        addFormField(formPanel, "Contact Number:", 50, 240, contactField = new JTextField());

        JPanel buttonPanel = new JPanel();
        buttonPanel.setBounds(50, 330, 300, 40);
        buttonPanel.setLayout(new GridLayout(1, 2, 20, 0));
        buttonPanel.setOpaque(false);

        JButton backButton = new JButton("BACK");
        styleSecondaryButton(backButton);
        backButton.addActionListener(e -> {
            f1.dispose();
            new BusSelectionFrame(source, destination, travelDate);
        });

        JButton submitButton = new JButton("CONFIRM");
        stylePrimaryButton(submitButton);
        submitButton.addActionListener(e -> confirmBooking(f1));

        buttonPanel.add(backButton);
        buttonPanel.add(submitButton);
        formPanel.add(buttonPanel);

        f1.add(formPanel);
        f1.setVisible(true);
    }

    private void addFormField(JPanel panel, String labelText, int x, int y, JTextField field) {
        JLabel label = new JLabel(labelText);
        label.setBounds(x, y, 150, 25);
        label.setFont(new Font("Arial", Font.PLAIN, 14));
        panel.add(label);
        
        field.setBounds(x, y + 25, 300, 35);
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        panel.add(field);
    }

    private void stylePrimaryButton(JButton button) {
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setForeground(Color.WHITE);
        button.setBackground(new Color(70, 130, 180));
        button.setBorderPainted(false);
        button.setFocusPainted(false);
    }

    private void styleSecondaryButton(JButton button) {
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setForeground(new Color(70, 130, 180));
        button.setBackground(Color.WHITE);
        button.setBorder(BorderFactory.createLineBorder(new Color(70, 130, 180)));
        button.setFocusPainted(false);
    }

    private void confirmBooking(JFrame parentFrame) {
        String name = nameField.getText().trim();
        String ageText = ageField.getText().trim();
        String gender = (String) genderBox.getSelectedItem();
        String contact = contactField.getText().trim();

        if (name.isEmpty() || ageText.isEmpty() || contact.isEmpty()) {
            JOptionPane.showMessageDialog(parentFrame, "All fields are required!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            int age = Integer.parseInt(ageText);
            if (age <= 0 || age > 120) {
                throw new NumberFormatException();
            }

            PaymentWindow paymentWindow = new PaymentWindow(parentFrame, price, () -> {
                try (Connection conn = DatabaseConnection.getConnection()) {
                    conn.setAutoCommit(false);

                    int passengerId = insertPassenger(conn, name, age, gender, contact);
                    createBooking(conn, passengerId);

                    conn.commit();
                    showTicket(parentFrame, passengerId);

                } catch (SQLException ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(parentFrame, "Database error during booking!", "Error", JOptionPane.ERROR_MESSAGE);
                }
            });

            paymentWindow.setVisible(true);

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(parentFrame, "Please enter a valid age (1–120)!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    
    private int insertPassenger(Connection conn, String name, int age, String gender, String contact) throws SQLException {
        String sql = "INSERT INTO passenger (pname, age, gender, contact_no) VALUES (?, ?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, name);
            stmt.setInt(2, age);
            stmt.setString(3, gender);
            stmt.setString(4, contact);
            stmt.executeUpdate();
            
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        throw new SQLException("Failed to insert passenger");
    }
    
    private void createBooking(Connection conn, int passengerId) throws SQLException {
        String sql = "INSERT INTO booking (tid, uid, bid, seat_no, travel_date, price) VALUES (?, ?, ?, ?, ?, ?)";
        
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, passengerId);
            stmt.setInt(2, UserSession.getUid());
            stmt.setInt(3, this.busId);
            stmt.setInt(4, generateSeatNumber());
            stmt.setDate(5, new java.sql.Date(this.travelDate.getTime()));
            stmt.setDouble(6, this.price);
            
            int rowsAffected = stmt.executeUpdate();
            
            if (rowsAffected == 0) {
                throw new SQLException("Failed to create booking");
            }
            
            updateBusAvailability(conn);
        }
    }

    private void updateBusAvailability(Connection conn) throws SQLException {
        String sql = "UPDATE bus SET availability = availability - 1 WHERE bid = ? AND availability > 0";
        
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, this.busId);
            int rowsUpdated = stmt.executeUpdate();
            
            if (rowsUpdated == 0) {
                conn.rollback();
                throw new SQLException("No seats available");
            }
        }
    }
    
    private void showTicket(JFrame parentFrame, int passengerId) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT p.pname, p.age, p.gender, b.source, b.destination, " +
                         "b.departure_time, bk.travel_date, bk.price, bk.seat_no " +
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
                        
                        String ticketInfo = String.format(
                            "=== TICKET CONFIRMED ===\n\n" +
                            "Passenger: %s (%d, %s)\n" +
                            "Journey: %s to %s\n" +
                            "Date: %s\n" +
                            "Departure: %s\n" +
                            "Seat: %d\n" +
                            "Price: ₹%.2f\n\n" +
                            "Ticket ID: %d\n\n" +
                            "Thank you for choosing us!",
                            rs.getString("pname"),
                            rs.getInt("age"),
                            rs.getString("gender"),
                            rs.getString("source"),
                            rs.getString("destination"),
                            dateFormat.format(rs.getDate("travel_date")),
                            timeFormat.format(rs.getTime("departure_time")),
                            rs.getInt("seat_no"),
                            rs.getDouble("price"),
                            passengerId
                        );
                        
                        JOptionPane.showMessageDialog(parentFrame, ticketInfo, "Booking Confirmed", JOptionPane.INFORMATION_MESSAGE);
                        parentFrame.dispose();
                        new Dashboard();
                    }
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(parentFrame, "Error retrieving ticket details!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private int generateSeatNumber() {
        return new Random().nextInt(40) + 1;
    }
}