package ui;

import service.AuthService;

import javax.swing.*;
import java.awt.*;


// Customer
// appear when user click "Register a New Customer" in login page
// allow user to register themselves
public class RegisterFrame extends JFrame {

    private JPanel mainPanel;
    private JLabel lblTitle;
    private JPanel formPanel;
    private JLabel lblUsername;
    private JTextField tfUsername;
    private JLabel lblPassword;
    private JPasswordField pfPassword;
    private JLabel lblName;
    private JTextField tfName;
    private JLabel lblEmail;
    private JTextField tfEmail;
    private JLabel lblPhone;
    private JTextField tfPhone;
    private JLabel lblCars; 
    private JTextField tfCars; 
    private JPanel buttonPanel;
    private JButton btnRegister;
    private JButton btnCancel;

    public RegisterFrame() {
        initializeUI();

        btnCancel.addActionListener(e -> dispose());
        btnRegister.addActionListener(e -> doRegister());
    }

    private void initializeUI() {
        setTitle("Register — Customer");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(440, 450); 
        setLocationRelativeTo(null);

        mainPanel = new JPanel();
        mainPanel.setBackground(new Color(255, 255, 255));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 25, 15, 25));
        setContentPane(mainPanel);
        mainPanel.setLayout(null);

        lblTitle = new JLabel("New Customer Registration", SwingConstants.CENTER);
        lblTitle.setBounds(25, 15, 374, 21);
        lblTitle.setFont(new Font("Baskerville Old Face", Font.BOLD, 16));
        mainPanel.add(lblTitle);

        formPanel = new JPanel();
        formPanel.setBackground(new Color(255, 255, 255));
        formPanel.setBounds(25, 46, 374, 300); 
        formPanel.setLayout(null);

        lblUsername = new JLabel("Username:");
        lblUsername.setFont(new Font("Baskerville Old Face", Font.ITALIC, 12));
        lblUsername.setBounds(0, 0, 183, 41);
        formPanel.add(lblUsername);
        tfUsername = new JTextField();
        tfUsername.setBounds(75, 0, 299, 41);
        formPanel.add(tfUsername);

        lblPassword = new JLabel("Password:");
        lblPassword.setFont(new Font("Baskerville Old Face", Font.ITALIC, 12));
        lblPassword.setBounds(0, 49, 183, 41);
        formPanel.add(lblPassword);
        pfPassword = new JPasswordField();
        pfPassword.setBounds(75, 49, 299, 41);
        formPanel.add(pfPassword);

        lblName = new JLabel("Full name:");
        lblName.setFont(new Font("Baskerville Old Face", Font.ITALIC, 12));
        lblName.setBounds(0, 98, 183, 41);
        formPanel.add(lblName);
        tfName = new JTextField();
        tfName.setBounds(75, 98, 299, 41);
        formPanel.add(tfName);

        lblEmail = new JLabel("Email:");
        lblEmail.setFont(new Font("Baskerville Old Face", Font.ITALIC, 12));
        lblEmail.setBounds(0, 147, 183, 41);
        formPanel.add(lblEmail);
        tfEmail = new JTextField();
        tfEmail.setBounds(75, 147, 299, 41);
        formPanel.add(tfEmail);

        lblPhone = new JLabel("Phone:");
        lblPhone.setFont(new Font("Baskerville Old Face", Font.ITALIC, 12));
        lblPhone.setBounds(0, 196, 183, 41);
        formPanel.add(lblPhone);
        tfPhone = new JTextField();
        tfPhone.setBounds(75, 196, 299, 41);
        formPanel.add(tfPhone);
        
        // --- NEW: Car Plate Field ---
        lblCars = new JLabel("Car Plate(s):");
        lblCars.setFont(new Font("Baskerville Old Face", Font.ITALIC, 12));
        lblCars.setBounds(0, 245, 183, 41);
        formPanel.add(lblCars);
        tfCars = new JTextField();
        tfCars.setBounds(75, 245, 299, 41);
        tfCars.setToolTipText("Separate multiple plates with a comma");
        formPanel.add(tfCars);

        mainPanel.add(formPanel);

        buttonPanel = new JPanel();
        buttonPanel.setBackground(new Color(255, 255, 255));
        buttonPanel.setBounds(25, 360, 374, 33); // Moved down
        buttonPanel.setLayout(null);
        
        btnRegister = new JButton("Register");
        btnRegister.setFont(new Font("Baskerville Old Face", Font.PLAIN, 11));
        btnRegister.setBounds(10, 5, 80, 23);
        buttonPanel.add(btnRegister);
        
        btnCancel = new JButton("Cancel");
        btnCancel.setFont(new Font("Baskerville Old Face", Font.PLAIN, 11));
        btnCancel.setBounds(299, 5, 65, 23);
        buttonPanel.add(btnCancel);

        mainPanel.add(buttonPanel);
    }

    private void doRegister() {
        String err = AuthService.registerCustomer(
                tfUsername.getText().trim(),
                new String(pfPassword.getPassword()),
                tfName.getText().trim(),
                tfEmail.getText().trim(),
                tfPhone.getText().trim(),
                tfCars.getText().trim().replace('|', ',')); // Format protection
                
        if (err != null) {
            JOptionPane.showMessageDialog(this, err, "Error", JOptionPane.ERROR_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this,
                    "Registration successful! You may now log in.",
                    "Info", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        }
    }
}