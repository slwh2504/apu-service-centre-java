package ui;

import model.*;
import service.UserService;

import javax.swing.*;
import java.awt.*;

// Staff
// appear when staff add or edit customer
public class AddEditUserFrame extends JFrame {

    private final String role;
    private final User existing;
    private final Runnable onSaved;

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
    private JButton btnSave;
    private JButton btnCancel;

    public AddEditUserFrame(String role, User existing, Runnable onSaved) {
        this.role = role;
        this.existing = existing;
        this.onSaved = onSaved;
        initializeUI();
        prefill(); // fill the fields when editing user profile

        btnCancel.addActionListener(e -> dispose());
        btnSave.addActionListener(e -> doSave());
    }

    private void initializeUI() {
        setTitle((existing == null ? "Add " : "Edit ") + role);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(420, 400); 
        setLocationRelativeTo(null);

        mainPanel = new JPanel();
        mainPanel.setLayout(new BorderLayout(0, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        setContentPane(mainPanel);

        lblTitle = new JLabel((existing == null ? "Add " : "Edit ") + role,
                SwingConstants.CENTER);
        lblTitle.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));
        mainPanel.add(lblTitle, BorderLayout.NORTH);

        formPanel = new JPanel();
        formPanel.setLayout(new GridLayout(6, 2, 8, 8));

        lblUsername = new JLabel("Username:");
        formPanel.add(lblUsername);
        tfUsername = new JTextField();
        formPanel.add(tfUsername);

        lblPassword = new JLabel("Password:");
        formPanel.add(lblPassword);
        pfPassword = new JPasswordField();
        formPanel.add(pfPassword);

        lblName = new JLabel("Full name:");
        formPanel.add(lblName);
        tfName = new JTextField();
        formPanel.add(tfName);

        lblEmail = new JLabel("Email:");
        formPanel.add(lblEmail);
        tfEmail = new JTextField();
        formPanel.add(tfEmail);

        lblPhone = new JLabel("Phone:");
        formPanel.add(lblPhone);
        tfPhone = new JTextField();
        formPanel.add(tfPhone);
        
        lblCars = new JLabel("Registered Cars:");
        formPanel.add(lblCars);
        tfCars = new JTextField();
        if (!role.equals("CUSTOMER")) {
            tfCars.setEditable(false);
            tfCars.setBackground(new Color(245, 245, 245));
            tfCars.setText("N/A - Customer Only");
        }
        formPanel.add(tfCars);

        mainPanel.add(formPanel, BorderLayout.CENTER);

        buttonPanel = new JPanel();
        buttonPanel.setLayout(new FlowLayout(FlowLayout.CENTER));
        btnSave = new JButton("Save");
        buttonPanel.add(btnSave);
        btnCancel = new JButton("Cancel");
        buttonPanel.add(btnCancel);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
    }

    // fill the fields with their current data if editing profile
    private void prefill() {
        if (existing == null) return;
        tfUsername.setText(existing.getUsername());
        
        tfUsername.setEditable(false);
        tfUsername.setBackground(new Color(245, 245, 245));
        tfUsername.setToolTipText("Username cannot be changed after registration.");
        
        pfPassword.setText(existing.getPassword());
        tfName.setText(existing.getName());
        tfEmail.setText(existing.getEmail());
        tfPhone.setText(existing.getPhone());
        
        if (existing instanceof Customer) {
            tfCars.setText(((Customer) existing).getRegisteredCars());
        }
    }

    // validate input and save file
    private void doSave() {
        String un = tfUsername.getText().trim();
        String pw = new String(pfPassword.getPassword());
        String nm = tfName.getText().trim();
        String em = tfEmail.getText().trim();
        String ph = tfPhone.getText().trim();
        String cars = tfCars.getText().trim().replace('|', ','); 

        // validation
        if (nm.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Full Name cannot be empty.", "Validation Error", JOptionPane.ERROR_MESSAGE); return;
        }
        if (un.length() < 3) {
            JOptionPane.showMessageDialog(this, "Username must be at least 3 characters long.", "Validation Error", JOptionPane.ERROR_MESSAGE); return;
        }
        if (pw.length() < 4) {
            JOptionPane.showMessageDialog(this, "Password must be at least 4 characters long.", "Validation Error", JOptionPane.ERROR_MESSAGE); return;
        }
        if (em.isEmpty() || !em.contains("@") || !em.contains(".")) {
            JOptionPane.showMessageDialog(this, "Please enter a valid email address (e.g., user@example.com).", "Validation Error", JOptionPane.ERROR_MESSAGE); return;
        }
        if (ph.isEmpty() || !ph.matches("^[0-9\\-\\+ ]{9,15}$")) {
            JOptionPane.showMessageDialog(this, "Please enter a valid contact number (e.g., 012-3456789).", "Validation Error", JOptionPane.ERROR_MESSAGE); return;
        }
        if (role.equals("CUSTOMER") && cars.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Customers must have at least one registered car plate.", "Validation Error", JOptionPane.ERROR_MESSAGE); return;
        }
        

        if (un.contains("|") || pw.contains("|") || nm.contains("|")
                || em.contains("|") || ph.contains("|")) {
            JOptionPane.showMessageDialog(this,
                    "The '|' character is not allowed.",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (existing == null) {
            User clashing = UserService.findByUsername(un);
            if (clashing != null) {
                JOptionPane.showMessageDialog(this,
                        "Username already taken.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }

        // generate new ID if adding or keep exist ID if editing
        String id = (existing != null)
                ? existing.getUserId()
                : UserService.generateNewId(role);

        User saved;
        switch (role) {
            case "MANAGER":       saved = new Manager(id, un, pw, nm, em, ph); break;
            case "COUNTER_STAFF": saved = new CounterStaff(id, un, pw, nm, em, ph); break;
            case "TECHNICIAN":    saved = new Technician(id, un, pw, nm, em, ph); break;
            case "CUSTOMER":      saved = new Customer(id, un, pw, nm, em, ph, cars); break; 
            default:
                JOptionPane.showMessageDialog(this, "Unknown role: " + role,
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
        }

        if (existing == null) UserService.addUser(saved);
        else UserService.updateUser(saved);

        if (onSaved != null) onSaved.run();
        dispose();
    }
}