package bus;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.Date;

public class BusReservationSystem {
    public static void main(String[] args) {
        new BusDetails();
    }
}

class BusDetails extends JFrame {

    public BusDetails() {
        JFrame f1 = new JFrame("Bus Details - Bus Reservation System");
        f1.setSize(700, 600);
        f1.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        f1.setLayout(null);
        f1.getContentPane().setBackground(new Color(240, 240, 240));

        JPanel headerPanel = new JPanel();
        headerPanel.setBounds(0, 0, 700, 80);
        headerPanel.setBackground(new Color(70, 130, 180));
        headerPanel.setLayout(null);
        
        JLabel titleLabel = new JLabel("Bus Details");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setBounds(280, 20, 200, 40);
        headerPanel.add(titleLabel);
        f1.add(headerPanel);

        JPanel formPanel = new JPanel();
        formPanel.setBounds(150, 150, 400, 350);
        formPanel.setBackground(Color.WHITE);
        formPanel.setLayout(null);
        formPanel.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200), 1));

        JLabel bookingDateLabel = new JLabel("Journey Date:");
        bookingDateLabel.setBounds(50, 40, 100, 25);
        bookingDateLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        formPanel.add(bookingDateLabel);

        SpinnerDateModel dateModel = new SpinnerDateModel();
        JSpinner dateSpinner = new JSpinner(dateModel);
        dateSpinner.setBounds(50, 65, 300, 35);
        JSpinner.DateEditor dateEditor = new JSpinner.DateEditor(dateSpinner, "dd MMM yyyy");
        dateSpinner.setEditor(dateEditor);
        dateSpinner.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        formPanel.add(dateSpinner);

        addComboBox(formPanel, "Source:", 50, 110, cities);
        addComboBox(formPanel, "Destination:", 50, 180, cities);

        JButton backButton = new JButton("BACK");
        backButton.setBounds(50, 270, 140, 40);
        backButton.setFont(new Font("Arial", Font.BOLD, 14));
        backButton.setForeground(new Color(70, 130, 180));
        backButton.setBackground(Color.WHITE);
        backButton.setBorder(BorderFactory.createLineBorder(new Color(70, 130, 180)));
        backButton.setFocusPainted(false);
        backButton.addActionListener(e -> {
            f1.dispose();
            System.exit(0);
        });
        formPanel.add(backButton);

        JButton nextButton = new JButton("SEARCH BUS");
        nextButton.setBounds(210, 270, 140, 40);
        nextButton.setFont(new Font("Arial", Font.BOLD, 14));
        nextButton.setForeground(Color.WHITE);
        nextButton.setBackground(new Color(70, 130, 180));
        nextButton.setBorderPainted(false);
        nextButton.setFocusPainted(false);
        nextButton.addActionListener(e -> {
            f1.dispose();
            String source = (String) ((JComboBox<?>)formPanel.getComponent(3)).getSelectedItem();
            String destination = (String) ((JComboBox<?>)formPanel.getComponent(5)).getSelectedItem();
            java.util.Date selectedUtilDate = (java.util.Date) dateSpinner.getValue();
            java.sql.Date travelDate = new java.sql.Date(selectedUtilDate.getTime());
            new BusSelectionFrame(source, destination, travelDate);
        });
        formPanel.add(nextButton);

        f1.add(formPanel);
        f1.setVisible(true);
    }

    private void addComboBox(JPanel panel, String labelText, int x, int y, String[] items) {
        JLabel label = new JLabel(labelText);
        label.setBounds(x, y, 100, 25);
        label.setFont(new Font("Arial", Font.PLAIN, 14));
        panel.add(label);

        JComboBox<String> comboBox = new JComboBox<>(items);
        comboBox.setBounds(x, y + 25, 300, 35);
        comboBox.setBackground(Color.WHITE);
        comboBox.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            BorderFactory.createEmptyBorder(0, 10, 0, 10)
        ));
        panel.add(comboBox);
    }

    private final String[] cities = {
        "Chennai", "Coimbatore", "Cuddalore", "Dindigul", "Erode",
        "Kanchipuram", "Karaikal", "Madurai", "Nagercoil",
        "Pondicherry", "Salem", "Thanjavur", "Tiruchirappalli",
        "Tirunelveli"
    };
}

class BusSelectionFrame extends JFrame {

    public BusSelectionFrame(String source, String destination, Date travelDate) {
        JFrame f1 = new JFrame("Available Buses - Bus Reservation System");
        f1.setSize(700, 600);
        f1.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        f1.setLayout(null);
        f1.getContentPane().setBackground(new Color(240, 240, 240));

        JPanel headerPanel = new JPanel();
        headerPanel.setBounds(0, 0, 700, 80);
        headerPanel.setBackground(new Color(70, 130, 180));
        headerPanel.setLayout(null);
        
        JLabel titleLabel = new JLabel("Available Buses");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setBounds(230, 20, 250, 40);
        headerPanel.add(titleLabel);
        f1.add(headerPanel);

        JPanel contentPanel = new JPanel();
        contentPanel.setBounds(150, 120, 400, 350);
        contentPanel.setBackground(Color.WHITE);
        contentPanel.setLayout(null);
        contentPanel.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200), 1));

        DefaultListModel<String> listModel = new DefaultListModel<>();
        JList<String> busList = new JList<>(listModel);
        busList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        JScrollPane scrollPane = new JScrollPane(busList);
        scrollPane.setBounds(50, 50, 300, 200);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        contentPanel.add(scrollPane);

        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT bid, departure_time, availability, price FROM bus " +
                       "WHERE source = ? AND destination = ? AND availability > 0";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, source);
            stmt.setString(2, destination);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                int bid = rs.getInt("bid");
                Time departure = rs.getTime("departure_time");
                int seats = rs.getInt("availability");
                double price = rs.getDouble("price");
                listModel.addElement(String.format(
                    "Bus %d | Departs: %s | Seats: %d | Price: ₹%.2f", 
                    bid, departure, seats, price
                ));
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }

        JButton backButton = new JButton("BACK");
        backButton.setBounds(50, 270, 140, 40);
        backButton.setFont(new Font("Arial", Font.BOLD, 14));
        backButton.setForeground(new Color(70, 130, 180));
        backButton.setBackground(Color.WHITE);
        backButton.setBorder(BorderFactory.createLineBorder(new Color(70, 130, 180)));
        backButton.setFocusPainted(false);
        backButton.addActionListener(e -> {
            f1.dispose();
            new BusDetails();
        });
        contentPanel.add(backButton);

        JButton proceedButton = new JButton("PROCEED");
        proceedButton.setBounds(210, 270, 140, 40);
        proceedButton.setFont(new Font("Arial", Font.BOLD, 14));
        proceedButton.setForeground(Color.WHITE); 
        proceedButton.setBackground(new Color(70, 130, 180));
        proceedButton.setBorderPainted(false);
        proceedButton.setFocusPainted(false);
        proceedButton.addActionListener(e -> {
            if (!busList.isSelectionEmpty()) {
                String selected = busList.getSelectedValue();
                int busId = Integer.parseInt(selected.split("Bus ")[1].split(" ")[0]);
                double price = Double.parseDouble(selected.split("Price: ₹")[1].split(" ")[0]);
                f1.dispose();
                new PassengerDetails(busId, travelDate, price, source, destination);
            }
        });
        contentPanel.add(proceedButton);

        f1.add(contentPanel);
        f1.setVisible(true);
    }

    private void styleButton(JButton button, int x, int y, int width, int height) {
        button.setBounds(x, y, width, height);
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setBorderPainted(false);
        button.setFocusPainted(false);
    }
}