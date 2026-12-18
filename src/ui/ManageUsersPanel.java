package ui;

import model.*;
import service.AppointmentService;
import service.UserService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.util.List;


// Manager
// appear in Manage User page
// allow manager to manage all user (except for manager)
public class ManageUsersPanel extends JPanel {
    private final User me;
    private JTable table;
    private DefaultTableModel tableModel;
    private TableRowSorter<DefaultTableModel> rowSorter; 
    private JTextField tfSearch; 

    public ManageUsersPanel(User me) {
        this.me = me;
        initializeUI();
        refreshTable(); 
    }

    private void initializeUI() {
        setBackground(new Color(250, 250, 250));
        setLayout(new BorderLayout(0, 20));
        setBorder(new EmptyBorder(25, 30, 25, 30));

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(new Color(250, 250, 250));
        
        JLabel lblTitle = new JLabel("User & Staff Management");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 24));
        topBar.add(lblTitle, BorderLayout.WEST);

        JPanel rightTopPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        rightTopPanel.setBackground(new Color(250, 250, 250));

        tfSearch = new JTextField(15);
        tfSearch.setText("Search...");
        tfSearch.setForeground(Color.GRAY);
        tfSearch.setFont(new Font("SansSerif", Font.PLAIN, 13));

        tfSearch.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent evt) {
                if (tfSearch.getText().equals("Search...")) {
                    tfSearch.setText("");
                    tfSearch.setForeground(Color.BLACK);
                }
            }
            public void focusLost(FocusEvent evt) {
                if (tfSearch.getText().isEmpty()) {
                    tfSearch.setForeground(Color.GRAY);
                    tfSearch.setText("Search...");
                }
            }
        });
        rightTopPanel.add(tfSearch);

        JButton btnFilter = createActionButton("Filter", false);
        btnFilter.setPreferredSize(new Dimension(80, 35));
        btnFilter.addActionListener(e -> applyFilter());
        rightTopPanel.add(btnFilter);

        JButton btnAdd = createActionButton("+ Add New User", true);
        btnAdd.addActionListener(e -> openUserForm(null)); 
        rightTopPanel.add(btnAdd);
        
        topBar.add(rightTopPanel, BorderLayout.EAST);
        
        add(topBar, BorderLayout.NORTH);

        JPanel tableContainer = new JPanel(new BorderLayout());
        tableContainer.setBackground(Color.WHITE);
        tableContainer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(230, 230, 230)),
                new EmptyBorder(10, 10, 10, 10)
        ));

        String[] cols = {"User ID", "Full Name", "Username", "System Role", "Contact"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };

        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION); 

        rowSorter = new TableRowSorter<>(tableModel);
        table.setRowSorter(rowSorter);
        
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setRowHeight(40);
        table.setFont(new Font("SansSerif", Font.PLAIN, 13));
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        table.getTableHeader().setBackground(new Color(242, 244, 247));
        
        tableContainer.add(new JScrollPane(table), BorderLayout.CENTER);
        add(tableContainer, BorderLayout.CENTER);

        JPanel bottomBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        bottomBar.setBackground(new Color(250, 250, 250));
        
        JButton btnEdit = createActionButton("Edit Selected", false);
        btnEdit.addActionListener(e -> doEditSelected());
        
        JButton btnDeactivate = createActionButton("Delete / Remove User", false);
        btnDeactivate.addActionListener(e -> doDeleteSelected());
        
        bottomBar.add(btnEdit);
        bottomBar.add(btnDeactivate);
        add(bottomBar, BorderLayout.SOUTH);
    }

    // load all user from text file
    private void refreshTable() {
        tableModel.setRowCount(0); 
        
        List<User> allUsers = UserService.loadAllUsers(); 
        
        if (allUsers != null) {
            for (User u : allUsers) {
                tableModel.addRow(new Object[]{
                        u.getUserId(), u.getName(), u.getUsername(), u.getRole(), u.getPhone()
                });
            }
        }
    }
    
    private void applyFilter() {
        String text = tfSearch.getText().trim();
        if (text.isEmpty() || text.equals("Search...")) {
            rowSorter.setRowFilter(null);
        } else {
            rowSorter.setRowFilter(RowFilter.regexFilter("(?i)" + text));
        }
    }

    // open the edit form
    private void doEditSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a user from the table first.", "Notice", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int modelRow = table.convertRowIndexToModel(row); 
        String userId = (String) tableModel.getValueAt(modelRow, 0);
        User targetUser = UserService.findById(userId); 
        
        if (targetUser != null) {
            // prevent manager amend manager's profile
            if (targetUser.getRole().equals("MANAGER")) {
                JOptionPane.showMessageDialog(this, 
                    "System Policy: Managers cannot be modified from the staff directory. Please use the 'My Profile' tab.", 
                    "Access Denied", JOptionPane.ERROR_MESSAGE);
                return;
            }
            openUserForm(targetUser); 
        }
    }

    //delete user
    private void doDeleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a user to delete.", "Notice", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int modelRow = table.convertRowIndexToModel(row); 
        String userId = (String) tableModel.getValueAt(modelRow, 0);
        String name = (String) tableModel.getValueAt(modelRow, 1);
        User targetUser = UserService.findById(userId); 

        // prevent delete other manager
        if (targetUser != null && targetUser.getRole().equals("MANAGER")) {
            JOptionPane.showMessageDialog(this, 
                "System Policy: Manager accounts cannot be deleted from the directory.", 
                "Access Denied", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // customize the warning message based on who is being deleted
        String warningMsg = "Are you sure you want to permanently remove " + name + "?";
        if (targetUser.getRole().equals("CUSTOMER")) {
            warningMsg += "\n\nNote: Any active appointments for this customer will automatically be CANCELLED.";
        } else if (targetUser.getRole().equals("TECHNICIAN") || targetUser.getRole().equals("COUNTER_STAFF")) {
            warningMsg += "\n\nNote: Any active appointments assigned to this staff member will be UNASSIGNED so others can take them.";
        }

        int confirm = JOptionPane.showConfirmDialog(this, warningMsg, "Confirm Deletion", JOptionPane.YES_NO_OPTION);
                
        if (confirm == JOptionPane.YES_OPTION) {
            
            // delete the user from the system
            UserService.deleteUser(userId); 
            
            // clean up
            java.util.List<Appointment> allAppts = AppointmentService.loadAll();
            
            if (allAppts != null) {
                for (Appointment a : allAppts) {
                    
                    // customer deleted -> cancel job
                    if (targetUser.getRole().equals("CUSTOMER") && a.getCustomerId().equals(userId)) {
                        a.setStatus("CANCELLED");
                        AppointmentService.update(a);
                    } 
                    // technician deleted -> unassign job
                    else if (targetUser.getRole().equals("TECHNICIAN") && a.getTechnicianId().equals(userId)) {
                        a.setTechnicianId("UNASSIGNED");
                        // If they were actively working on it, put it back in the queue
                        if (a.getStatus().equals("IN_PROGRESS")) {
                            a.setStatus("SCHEDULED"); 
                        }
                        AppointmentService.update(a);
                    }
                    // staff deleted -> unassign job
                    else if (targetUser.getRole().equals("COUNTER_STAFF") && a.getCounterStaffId().equals(userId)) {
                        a.setCounterStaffId("UNASSIGNED");
                        AppointmentService.update(a);
                    }
                }
            }
            
            refreshTable();
            JOptionPane.showMessageDialog(this, "User successfully removed.");
        }
    }

    // open a dialog to add or edit user
    private void openUserForm(User existingUser) {
        boolean isEdit = (existingUser != null);
        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this), isEdit ? "Edit User Account" : "Register New User", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setSize(400, 500); // slightly taller to fit car plate row
        dialog.setLocationRelativeTo(this);
        
        JPanel panel = new JPanel(new GridLayout(7, 2, 10, 15)); 
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        panel.setBackground(Color.WHITE);

        JTextField tfName = new JTextField();
        JTextField tfUsername = new JTextField();
        JPasswordField pfPassword = new JPasswordField();
        JTextField tfEmail = new JTextField(); 
        JTextField tfPhone = new JTextField();
        JTextField tfCars = new JTextField(); 
        
        String[] roles = {"CUSTOMER", "TECHNICIAN", "COUNTER_STAFF", "MANAGER"};
        JComboBox<String> cbRole = new JComboBox<>(roles);

        cbRole.addActionListener(e -> {
            if (cbRole.getSelectedItem().equals("CUSTOMER")) {
                tfCars.setEditable(true);
                tfCars.setBackground(Color.WHITE);
                if (!isEdit) tfCars.setText("");
            } else {
                tfCars.setEditable(false);
                tfCars.setBackground(new Color(245, 245, 245));
                tfCars.setText("N/A - Customer Only");
            }
        });


        if (isEdit) {
            tfName.setText(existingUser.getName());
            tfUsername.setText(existingUser.getUsername());
            pfPassword.setText(existingUser.getPassword());
            tfEmail.setText(existingUser.getEmail()); 
            tfPhone.setText(existingUser.getPhone());
            cbRole.setSelectedItem(existingUser.getRole());
            
            if (existingUser instanceof Customer) {
                tfCars.setText(((Customer) existingUser).getRegisteredCars());
            } else {
                tfCars.setText("N/A - Customer Only");
                tfCars.setEditable(false);
                tfCars.setBackground(new Color(245, 245, 245));
            }
            
            tfUsername.setEditable(false); 
            cbRole.setEnabled(false); 
        } else {
            if (!cbRole.getSelectedItem().equals("CUSTOMER")) {
                tfCars.setText("N/A - Customer Only");
                tfCars.setEditable(false);
                tfCars.setBackground(new Color(245, 245, 245));
            }
        }

        panel.add(new JLabel("Full Name:")); panel.add(tfName);
        panel.add(new JLabel("Username:")); panel.add(tfUsername);
        panel.add(new JLabel("Password:")); panel.add(pfPassword);
        panel.add(new JLabel("Email Address:")); panel.add(tfEmail);
        panel.add(new JLabel("Contact No:")); panel.add(tfPhone);
        panel.add(new JLabel("System Role:")); panel.add(cbRole);
        panel.add(new JLabel("Registered Cars:")); panel.add(tfCars); 

        JButton btnSave = createActionButton("Save User", true);
        btnSave.addActionListener(e -> {
            String n = tfName.getText().trim();
            String u = tfUsername.getText().trim();
            String p = new String(pfPassword.getPassword());
            String em = tfEmail.getText().trim(); 
            String ph = tfPhone.getText().trim();
            String r = (String) cbRole.getSelectedItem();
            String cars = tfCars.getText().trim().replace('|', ','); 
            
            // validation
            if (n.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Full Name cannot be empty.", "Validation Error", JOptionPane.ERROR_MESSAGE); return;
            }
            if (u.length() < 3) {
                JOptionPane.showMessageDialog(dialog, "Username must be at least 3 characters long.", "Validation Error", JOptionPane.ERROR_MESSAGE); return;
            }
            if (p.length() < 4) {
                JOptionPane.showMessageDialog(dialog, "Password must be at least 4 characters long.", "Validation Error", JOptionPane.ERROR_MESSAGE); return;
            }
            if (em.isEmpty() || !em.contains("@") || !em.contains(".")) {
                JOptionPane.showMessageDialog(dialog, "Please enter a valid email address (e.g., user@example.com).", "Validation Error", JOptionPane.ERROR_MESSAGE); return;
            }
            if (ph.isEmpty() || !ph.matches("^[0-9\\-\\+ ]{9,15}$")) {
                JOptionPane.showMessageDialog(dialog, "Please enter a valid contact number (e.g., 012-3456789).", "Validation Error", JOptionPane.ERROR_MESSAGE); return;
            }
            
            if (r.equals("CUSTOMER") && cars.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Customers must have at least one registered car plate.", "Validation Error", JOptionPane.ERROR_MESSAGE); return;
            }
            
            
            if (isEdit) {
                existingUser.setName(n); 
                existingUser.setPassword(p); 
                existingUser.setEmail(em); 
                existingUser.setPhone(ph);
                if (existingUser instanceof Customer) {
                    ((Customer) existingUser).setRegisteredCars(cars);
                }
                UserService.updateUser(existingUser); 
                JOptionPane.showMessageDialog(dialog, "Account updated successfully.");
            } else {
                String newId = UserService.generateNewId(r);
                
                User newUser = null;
                if (r.equals("CUSTOMER")) newUser = new Customer(newId, u, p, n, em, ph, cars); 
                else if (r.equals("TECHNICIAN")) newUser = new Technician(newId, u, p, n, em, ph);
                else if (r.equals("COUNTER_STAFF")) newUser = new CounterStaff(newId, u, p, n, em, ph);
                else if (r.equals("MANAGER")) newUser = new Manager(newId, u, p, n, em, ph);

                if (newUser != null) {
                    UserService.addUser(newUser); 
                    JOptionPane.showMessageDialog(dialog, "New user registered successfully! ID: " + newId);
                }
            }
            dialog.dispose();
            refreshTable(); 
        });

        dialog.setLayout(new BorderLayout());
        dialog.add(panel, BorderLayout.CENTER);
        JPanel bottom = new JPanel(); bottom.setBackground(Color.WHITE); bottom.add(btnSave);
        dialog.add(bottom, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private JButton createActionButton(String text, boolean primary) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("SansSerif", Font.BOLD, 13));
        btn.setOpaque(true); btn.setContentAreaFilled(true); btn.setBorderPainted(false); btn.setFocusPainted(false);
        btn.setPreferredSize(new Dimension(160, 40));
        if (primary) {
            btn.setBackground(new Color(30, 40, 55)); btn.setForeground(Color.WHITE);
        } else {
            btn.setBackground(Color.WHITE); btn.setForeground(Color.DARK_GRAY); btn.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY)); btn.setBorderPainted(true);
        }
        return btn;
    }
}