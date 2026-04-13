package bus;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.ActionListener;

public class PaymentWindow extends JDialog {
    private static final Color PRIMARY_COLOR = new Color(70, 130, 180);
    private static final Color SECONDARY_COLOR = new Color(240, 240, 240);
    private static final Color BORDER_COLOR = new Color(200, 200, 200);
    private static final Color BUTTON_COLOR = new Color(220, 220, 220);
    
    private static final Font TITLE_FONT = new Font("Arial", Font.BOLD, 24);
    private static final Font SUBTITLE_FONT = new Font("Arial", Font.BOLD, 16);
    private static final Font LABEL_FONT = new Font("Arial", Font.PLAIN, 14);
    private static final Font BUTTON_FONT = new Font("Arial", Font.BOLD, 14);
    
    private JPanel rightPanel;
    private JPanel qrPanel;
    private JPanel cardDetailsPanel;
    private JTextField cardNumberField;
    private JTextField nameField;
    private JTextField cvvField;

    public interface PaymentCallback {
        void onPaymentSuccess();
    }

    public PaymentWindow(JFrame parent, double amount, PaymentCallback callback) {
        super(parent, "Payment - Bus Reservation System", true);
        initializeWindow(parent, amount, callback);
    }

    private void initializeWindow(JFrame parent, double amount, PaymentCallback callback) {
        setSize(900, 600);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());
        getContentPane().setBackground(SECONDARY_COLOR);

        JPanel mainPanel = createMainPanel();
        add(mainPanel, BorderLayout.CENTER);

        JPanel leftPanel = createLeftPanel(amount);
        mainPanel.add(leftPanel);

        rightPanel = createRightPanel();
        mainPanel.add(rightPanel);

        qrPanel = createQrPanel();
        cardDetailsPanel = createCardDetailsPanel();
        showQrCode();

        setupPaymentActions(leftPanel, callback);
    }

    private JPanel createMainPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 2, 10, 0));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        panel.setBackground(SECONDARY_COLOR);
        return panel;
    }

    private JPanel createLeftPanel(double amount) {
        JPanel panel = new JPanel(null);
        panel.setPreferredSize(new Dimension(400, 550));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));

        JLabel titleLabel = new JLabel("Payment Method", SwingConstants.CENTER);
        titleLabel.setFont(TITLE_FONT);
        titleLabel.setForeground(PRIMARY_COLOR);
        titleLabel.setBounds(0, 20, 400, 40);
        panel.add(titleLabel);

        JLabel amountLabel = new JLabel("Amount to Pay: ₹" + String.format("%.2f", amount), SwingConstants.CENTER);
        amountLabel.setFont(SUBTITLE_FONT);
        amountLabel.setForeground(PRIMARY_COLOR);
        amountLabel.setBounds(0, 70, 400, 30);
        panel.add(amountLabel);

        int buttonY = 120;
        int buttonHeight = 45;
        int buttonGap = 60;
        
        JButton upiButton = createPaymentButton("UPI Payment", 50, buttonY, 300, buttonHeight);
        JButton creditCardButton = createPaymentButton("Credit Card", 50, buttonY + buttonGap, 300, buttonHeight);
        JButton debitCardButton = createPaymentButton("Debit Card", 50, buttonY + 2*buttonGap, 300, buttonHeight);

        panel.add(upiButton);
        panel.add(creditCardButton);
        panel.add(debitCardButton);

        return panel;
    }

    private JPanel createRightPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setPreferredSize(new Dimension(400, 550));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));
        return panel;
    }

    private JButton createPaymentButton(String text, int x, int y, int w, int h) {
        JButton button = new JButton(text);
        button.setBounds(x, y, w, h);
        button.setFont(LABEL_FONT);
        button.setBackground(BUTTON_COLOR);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        return button;
    }

    private void setupPaymentActions(JPanel leftPanel, PaymentCallback callback) {
        JButton payButton = new JButton("PAY NOW");
        payButton.setBounds(50, 400, 300, 45);
        payButton.setFont(BUTTON_FONT);
        payButton.setForeground(Color.WHITE);
        payButton.setBackground(PRIMARY_COLOR);
        payButton.setBorderPainted(false);
        payButton.setFocusPainted(false);
        payButton.setEnabled(true);
        leftPanel.add(payButton);

        ActionListener upiListener = e -> {
            showQrCode();
            payButton.setEnabled(true);
        };

        ActionListener cardPaymentListener = e -> {
            showCardDetails();
            validateCardDetails(payButton);
        };

        for (Component comp : leftPanel.getComponents()) {
            if (comp instanceof JButton) {
                JButton button = (JButton) comp;
                if (button.getText().equals("UPI Payment")) {
                    button.addActionListener(upiListener);
                } else {
                    button.addActionListener(cardPaymentListener);
                }
            }
        }

        DocumentListener docListener = new DocumentListener() {
            public void changedUpdate(DocumentEvent e) { validateCardDetails(payButton); }
            public void removeUpdate(DocumentEvent e) { validateCardDetails(payButton); }
            public void insertUpdate(DocumentEvent e) { validateCardDetails(payButton); }
        };

        cardNumberField.getDocument().addDocumentListener(docListener);
        nameField.getDocument().addDocumentListener(docListener);
        cvvField.getDocument().addDocumentListener(docListener);

        payButton.addActionListener(e -> processPayment(callback));
    }

    private void processPayment(PaymentCallback callback) {
        JOptionPane.showMessageDialog(this, 
            "Processing your payment...", 
            "Payment in Progress", 
            JOptionPane.INFORMATION_MESSAGE);

        new Thread(() -> {
            try {
                Thread.sleep(2000);
                SwingUtilities.invokeLater(() -> {
                    JOptionPane.showMessageDialog(this,
                        "Payment Successful!",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);
                    dispose();
                    callback.onPaymentSuccess();
                });
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
            }
        }).start();
    }

    private void showQrCode() {
        rightPanel.removeAll();
        rightPanel.add(qrPanel, BorderLayout.CENTER);
        rightPanel.revalidate();
        rightPanel.repaint();
    }

    private void showCardDetails() {
        rightPanel.removeAll();
        rightPanel.add(cardDetailsPanel, BorderLayout.CENTER);
        rightPanel.revalidate();
        rightPanel.repaint();
    }

    private void validateCardDetails(JButton payButton) {
        boolean valid = cardNumberField.getText().replaceAll("\\s", "").length() >= 16 &&
                        !nameField.getText().trim().isEmpty() &&
                        cvvField.getText().length() == 3;
        payButton.setEnabled(valid);
    }

    private JPanel createQrPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));
        panel.setBackground(Color.WHITE);

        JLabel qrLabel = new JLabel();
        qrLabel.setHorizontalAlignment(SwingConstants.CENTER);

        try {
            java.net.URL imageUrl = getClass().getResource("qr.jpg");
            if (imageUrl != null) {
                ImageIcon qrIcon = new ImageIcon(imageUrl);
                Image scaled = qrIcon.getImage().getScaledInstance(250, 250, Image.SCALE_SMOOTH);
                qrLabel.setIcon(new ImageIcon(scaled));
            } else {
                qrLabel.setText("UPI QR Code");
                qrLabel.setFont(new Font("Arial", Font.PLAIN, 16));
            }
        } catch (Exception e) {
            qrLabel.setText("Scan to Pay");
            qrLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        }

        panel.add(qrLabel, BorderLayout.CENTER);

        JLabel upiIdLabel = new JLabel("UPI ID: payment@busreservation", SwingConstants.CENTER);
        upiIdLabel.setFont(LABEL_FONT);
        upiIdLabel.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));
        panel.add(upiIdLabel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createCardDetailsPanel() {
        JPanel panel = new JPanel(null);
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        int labelWidth = 120;
        int fieldWidth = 240;
        int fieldHeight = 35;
        int yStart = 30;
        int yGap = 50;

        addFormField(panel, "Card Number:", 0, yStart, labelWidth, fieldWidth, fieldHeight);
        cardNumberField = createTextField(0, yStart, fieldWidth, fieldHeight);
        panel.add(cardNumberField);

        addFormField(panel, "Name on Card:", 0, yStart + yGap, labelWidth, fieldWidth, fieldHeight);
        nameField = createTextField(0, yStart + yGap, fieldWidth, fieldHeight);
        panel.add(nameField);

        JLabel expiryLabel = new JLabel("Expiry Date:");
        expiryLabel.setBounds(0, yStart + 2*yGap, labelWidth, 20);
        expiryLabel.setFont(LABEL_FONT);
        panel.add(expiryLabel);

        JComboBox<String> monthCombo = new JComboBox<>(new String[]{"01","02","03","04","05","06","07","08","09","10","11","12"});
        monthCombo.setBounds(labelWidth, yStart + 2*yGap, 80, fieldHeight);
        panel.add(monthCombo);

        JComboBox<String> yearCombo = new JComboBox<>(new String[]{"2025", "2026", "2027", "2028", "2029", "2030"});
        yearCombo.setBounds(labelWidth + 90, yStart + 2*yGap, 80, fieldHeight);
        panel.add(yearCombo);

        addFormField(panel, "CVV:", 0, yStart + 3*yGap, labelWidth, 80, fieldHeight);
        cvvField = createTextField(0, yStart + 3*yGap, 80, fieldHeight);
        panel.add(cvvField);

        return panel;
    }

    private void addFormField(JPanel panel, String labelText, int x, int y, int labelWidth, int fieldWidth, int fieldHeight) {
        JLabel label = new JLabel(labelText);
        label.setBounds(x, y, labelWidth, 20);
        label.setFont(LABEL_FONT);
        panel.add(label);
    }

    private JTextField createTextField(int xOffset, int y, int width, int height) {
        JTextField textField = new JTextField();
        textField.setBounds(120, y, width, height);
        textField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        return textField;
    }
}