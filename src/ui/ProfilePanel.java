package ui;

import model.Customer;
import model.User;
import service.UserService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

// All user
// appear in My Profile page
// allow user to view or edit their profile
public class ProfilePanel extends JPanel {

    private final User user;
    private final Runnable onProfileSaved;

    private JLabel lblTitle;
    private JPanel formPanel;
    private JTextField tfId;
    private JTextField tfRole;
    private JTextField tfUsername;
    private JPasswordField pfPassword;
    private JTextField tfName;
    private JTextField tfEmail;
    private JTextField tfPhone;
    private JTextField tfCars; 
    private JButton btnSave;

    public ProfilePanel(User user, Runnable onProfileSaved) {
        this.user = user;
        this.onProfileSaved = onProfileSaved; 
        initializeUI();
        prefill();
    }

    private void initializeUI() {
        setBackground(new Color(250, 250, 250));
        setLayout(new BorderLayout(0, 20));
        setBorder(new EmptyBorder(20, 30, 20, 30));

        lblTitle = new JLabel("My Profile Settings");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 24));
        add(lblTitle, BorderLayout.NORTH);

        JPanel cardPanel = new JPanel();
        cardPanel.setBackground(Color.WHITE);
        cardPanel.setLayout(new BorderLayout(0, 20));
        cardPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(230, 230, 230)),
                new EmptyBorder(25, 30, 25, 30)
        ));

        formPanel = new JPanel();
        formPanel.setBackground(Color.WHITE);
        formPanel.setLayout(new GridLayout(8, 2, 15, 15)); 

        Font labelFont = new Font("SansSerif", Font.BOLD, 13);
        Font fieldFont = new Font("SansSerif", Font.PLAIN, 14);

        formPanel.add(createLabel("User ID (System Generated):", labelFont));
        tfId = new JTextField();
        tfId.setFont(fieldFont);
        tfId.setEditable(false);
        tfId.setBackground(new Color(245, 245, 245));
        formPanel.add(tfId);

        formPanel.add(createLabel("Account Role:", labelFont));
        tfRole = new JTextField();
        tfRole.setFont(fieldFont);
        tfRole.setEditable(false);
        tfRole.setBackground(new Color(245, 245, 245));
        formPanel.add(tfRole);

        formPanel.add(createLabel("Username:", labelFont));
        tfUsername = new JTextField();
        tfUsername.setFont(fieldFont);
        formPanel.add(tfUsername);

        formPanel.add(createLabel("Password:", labelFont));
        pfPassword = new JPasswordField();
        pfPassword.setFont(fieldFont);
        formPanel.add(pfPassword);

        formPanel.add(createLabel("Full Name:", labelFont));
        tfName = new JTextField();
        tfName.setFont(fieldFont);
        formPanel.add(tfName);

        formPanel.add(createLabel("Email Address:", labelFont));
        tfEmail = new JTextField();
        tfEmail.setFont(fieldFont);
        formPanel.add(tfEmail);

        formPanel.add(createLabel("Phone Number:", labelFont));
        tfPhone = new JTextField();
        tfPhone.setFont(fieldFont);
        formPanel.add(tfPhone);

        formPanel.add(createLabel("Registered Cars (e.g., VFA123, VFA456):", labelFont));
        tfCars = new JTextField();
        tfCars.setFont(fieldFont);
        if (!user.getRole().equals("CUSTOMER")) {
            tfCars.setEditable(false);
            tfCars.setBackground(new Color(245, 245, 245));
            tfCars.setText("N/A - Customer Only");
        }
        formPanel.add(tfCars);

        cardPanel.add(formPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBackground(Color.WHITE);
        
        btnSave = new JButton("Save Changes");
        btnSave.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnSave.setOpaque(true);
        btnSave.setContentAreaFilled(true);
        btnSave.setBorderPainted(false);
        btnSave.setBackground(new Color(30, 40, 55));
        btnSave.setForeground(Color.WHITE);
        btnSave.setFocusPainted(false);
        btnSave.setPreferredSize(new Dimension(150, 40));
        btnSave.addActionListener(e -> doSave());
        
        buttonPanel.add(btnSave);
        cardPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(cardPanel, BorderLayout.CENTER);
        
        JPanel filler = new JPanel();
        filler.setBackground(new Color(250, 250, 250));
        add(filler, BorderLayout.SOUTH);
    }

    private JLabel createLabel(String text, Font font) {
        JLabel label = new JLabel(text);
        label.setFont(font);
        label.setForeground(new Color(80, 80, 80));
        return label;
    }

    private void prefill() {
        tfId.setText(user.getUserId());
        tfRole.setText(user.getRole());
        tfUsername.setText(user.getUsername());
        pfPassword.setText(user.getPassword());
        tfName.setText(user.getName());
        tfEmail.setText(user.getEmail());
        tfPhone.setText(user.getPhone());
        
        if (user instanceof Customer) {
            tfCars.setText(((Customer) user).getRegisteredCars());
        }
    }

    private void doSave() {
        String un = tfUsername.getText().trim();
        String pw = new String(pfPassword.getPassword());
        String nm = tfName.getText().trim();
        String em = tfEmail.getText().trim();
        String ph = tfPhone.getText().trim();
        String cars = tfCars.getText().trim(); // --- Get cars data ---

        if (un.length() < 3) {
            JOptionPane.showMessageDialog(this, "Username is too short. It must be at least 3 characters long.", "Invalid Username", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (pw.length() < 4) {
            JOptionPane.showMessageDialog(this, "Password is too short. It must be at least 4 characters long.", "Invalid Password", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (nm.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Full Name cannot be empty.", "Missing Name", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (em.isEmpty() || !em.contains("@") || !em.contains(".")) {
            JOptionPane.showMessageDialog(this, "Please enter a valid email address (e.g., user@example.com).", "Invalid Email", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (ph.isEmpty() || !ph.matches("^[0-9\\-\\+ ]{9,15}$")) {
            JOptionPane.showMessageDialog(this, "Please enter a valid contact number (e.g., 012-3456789).", "Validation Error", JOptionPane.ERROR_MESSAGE); return;
        }
        
        user.setUsername(un);
        user.setPassword(pw);
        user.setName(nm);
        user.setEmail(em);
        user.setPhone(ph);
        
        if (user instanceof Customer) {
            // Prevent the '|' character from corrupting the text file
            ((Customer) user).setRegisteredCars(cars.replace('|', ','));
        }
        
        UserService.updateUser(user);

        JOptionPane.showMessageDialog(this,
                "Profile updated successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
        
        if (onProfileSaved != null) {
            onProfileSaved.run();
        }
    }
}