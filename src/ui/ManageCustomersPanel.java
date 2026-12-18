package ui;

import model.Appointment;
import model.User;
import service.AppointmentService;
import service.UserService;
import ui.AddEditUserFrame;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.util.List;

// Staff
// appear in Manage Customer page
// allow staff to manage customer account
public class ManageCustomersPanel extends JPanel {

    private JTable table;
    private DefaultTableModel tableModel;
    private TableRowSorter<DefaultTableModel> rowSorter;
    private JTextField tfSearch; 

    public ManageCustomersPanel() {
        initializeUI();
        refreshTable();
    }

    private void initializeUI() {
        setBackground(new Color(250, 250, 250));
        setLayout(new BorderLayout(0, 20));
        setBorder(new EmptyBorder(25, 30, 25, 30));

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(new Color(250, 250, 250));
        
        JLabel lblTitle = new JLabel("Customer Records");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 24));
        topBar.add(lblTitle, BorderLayout.WEST);

        // filter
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

        JButton btnFilter = createModernButton("Filter", false);
        btnFilter.setPreferredSize(new Dimension(80, 35));
        btnFilter.addActionListener(e -> applyFilter());
        rightTopPanel.add(btnFilter);

        JButton btnAdd = createModernButton("+ Add Customer", true);
        btnAdd.setPreferredSize(new Dimension(140, 35)); 
        btnAdd.addActionListener(e -> doAdd());
        rightTopPanel.add(btnAdd);
        
        topBar.add(rightTopPanel, BorderLayout.EAST);

        
        add(topBar, BorderLayout.NORTH);

        JPanel tableContainer = new JPanel(new BorderLayout());
        tableContainer.setBackground(Color.WHITE);
        tableContainer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(230, 230, 230)),
                new EmptyBorder(10, 10, 10, 10)
        ));

        String[] columns = {"Customer ID", "Username", "Name", "Email", "Phone"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        
        rowSorter = new TableRowSorter<>(tableModel);
        table.setRowSorter(rowSorter);
        
        table.setShowGrid(false);
        table.setRowHeight(40);
        table.setFont(new Font("SansSerif", Font.PLAIN, 13));
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        table.getTableHeader().setBackground(new Color(242, 244, 247));
        
        tableContainer.add(new JScrollPane(table), BorderLayout.CENTER);
        add(tableContainer, BorderLayout.CENTER);

        JPanel bottomBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        bottomBar.setBackground(new Color(250, 250, 250));
        
        JButton btnEdit = createModernButton("Edit Selected", false);
        btnEdit.addActionListener(e -> doEdit());
        
        JButton btnDelete = createModernButton("Delete Selected", false);
        btnDelete.addActionListener(e -> doDelete());
        
        JButton btnRefresh = createModernButton("Refresh", false);
        btnRefresh.addActionListener(e -> {
            refreshTable();
            tfSearch.setText("Search...");
            tfSearch.setForeground(Color.GRAY);
            rowSorter.setRowFilter(null);
        });
        
        bottomBar.add(btnEdit);
        bottomBar.add(btnDelete);
        bottomBar.add(btnRefresh);
        add(bottomBar, BorderLayout.SOUTH);
    }

    // load all customer and refresh table
    private void refreshTable() {
        tableModel.setRowCount(0);
        for (User u : UserService.findByRole("CUSTOMER")) {
            tableModel.addRow(new Object[]{u.getUserId(), u.getUsername(), u.getName(), u.getEmail(), u.getPhone()});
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

    // open AddEditUserFrame and add a new customer
    private void doAdd() {
        new AddEditUserFrame("CUSTOMER", null, this::refreshTable).setVisible(true);
    }

    // open AddEditUserFrame and edit customer profile
    private void doEdit() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pick a customer first.", "Error", JOptionPane.ERROR_MESSAGE); return;
        }
        
        int modelRow = table.convertRowIndexToModel(row); 
        User u = UserService.findById((String) tableModel.getValueAt(modelRow, 0));
        if (u == null) return;
        new AddEditUserFrame("CUSTOMER", u, this::refreshTable).setVisible(true);
    }

    // delete customer
    private void doDelete() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pick a customer first.", "Error", JOptionPane.ERROR_MESSAGE); return;
        }
        
        int modelRow = table.convertRowIndexToModel(row);
        String id = (String) tableModel.getValueAt(modelRow, 0);
        String name = (String) tableModel.getValueAt(modelRow, 2);
        
        int r = JOptionPane.showConfirmDialog(this, 
                "Are you sure you want to permanently delete customer " + name + " (" + id + ")?\n\nNote: Any active appointments for this customer will automatically be CANCELLED.", 
                "Confirm Deletion", JOptionPane.YES_NO_OPTION);
                
        if (r == JOptionPane.YES_OPTION) {
            // delete the user
            UserService.deleteUser(id);
            
            // cancel their appointments
            List<Appointment> userAppts = AppointmentService.findByCustomer(id);
            if (userAppts != null) {
                for (Appointment a : userAppts) {
                    a.setStatus("CANCELLED");
                    AppointmentService.update(a); 
                }
            }
            
            refreshTable();
            JOptionPane.showMessageDialog(this, "Customer deleted and associated appointments cancelled successfully.");
        }
    }

    private JButton createModernButton(String text, boolean primary) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("SansSerif", Font.BOLD, 13));
        btn.setOpaque(true); btn.setContentAreaFilled(true); btn.setBorderPainted(false); btn.setFocusPainted(false);
        btn.setPreferredSize(new Dimension(160, 40));
        if(primary) { btn.setBackground(new Color(30, 40, 55)); btn.setForeground(Color.WHITE); } 
        else { btn.setBackground(Color.WHITE); btn.setForeground(Color.DARK_GRAY); btn.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY)); btn.setBorderPainted(true); }
        return btn;
    }
}