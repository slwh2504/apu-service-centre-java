package ui;

import model.Appointment;
import model.CounterStaff;
import model.User; 
import service.AppointmentService;
import service.UserService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.format.DateTimeFormatter;
import java.util.List;


// Staff
// appear after staff logged in and view all appointment
public class AppointmentsPanel extends JPanel {

    private final CounterStaff me;
    private JTable table;
    private DefaultTableModel tableModel;
    private TableRowSorter<DefaultTableModel> rowSorter; 
    private JTextField tfSearch; 

    public AppointmentsPanel(CounterStaff me) {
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
        
        JLabel lblTitle = new JLabel("All Appointments");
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

        JButton btnCreate = createModernButton("+ Create Appointment", true);
        btnCreate.setPreferredSize(new Dimension(180, 35)); // Adjusted size to fit header
        btnCreate.addActionListener(e -> new CreateAppointmentDialog(me, this::refreshTable).setVisible(true));
        rightTopPanel.add(btnCreate);
        
        topBar.add(rightTopPanel, BorderLayout.EAST);
        
        add(topBar, BorderLayout.NORTH);

        JPanel tableContainer = new JPanel(new BorderLayout());
        tableContainer.setBackground(Color.WHITE);
        tableContainer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(230, 230, 230)),
                new EmptyBorder(10, 10, 10, 10)
        ));

        String[] columns = {"Appt ID", "Customer", "Car Plate", "Technician", "Service", "Date / Time", "Status"};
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
        
        // double click to view appointment details
        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent me) {
                if (me.getClickCount() == 2) viewDetails();
            }
        });
        
        tableContainer.add(new JScrollPane(table), BorderLayout.CENTER);
        add(tableContainer, BorderLayout.CENTER);

        JPanel bottomBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        bottomBar.setBackground(new Color(250, 250, 250));
        
        JButton btnView = createModernButton("View Details", false);
        btnView.addActionListener(e -> viewDetails());
        
        JButton btnReassign = createModernButton("Re-assign Technician", false);
        btnReassign.addActionListener(e -> doReassign());
        
        JButton btnCancel = createModernButton("Cancel Job", false);
        btnCancel.setForeground(new Color(200, 50, 50)); 
        btnCancel.addActionListener(e -> doCancel());
        
        JButton btnRefresh = createModernButton("Refresh Data", false);
        btnRefresh.addActionListener(e -> {
            refreshTable();
            tfSearch.setText("Search...");
            tfSearch.setForeground(Color.GRAY);
            rowSorter.setRowFilter(null);
        });
        
        bottomBar.add(btnView);
        bottomBar.add(btnReassign); 
        bottomBar.add(btnCancel);  
        bottomBar.add(btnRefresh);
        add(bottomBar, BorderLayout.SOUTH);
    }
    
    private void applyFilter() {
        String text = tfSearch.getText().trim();
        if (text.isEmpty() || text.equals("Search...")) {
            rowSorter.setRowFilter(null);
        } else {
            rowSorter.setRowFilter(RowFilter.regexFilter("(?i)" + text));
        }
    }

    // show a detail pop up
    private void viewDetails() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select an appointment first.", "Notice", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int modelRow = table.convertRowIndexToModel(row); 
        String apptId = (String) tableModel.getValueAt(modelRow, 0);
        Appointment a = AppointmentService.findById(apptId);
        if (a == null) return;

        String details = "Appointment ID: " + a.getAppointmentId() + "\n" +
                         "Customer: " + UserService.displayName(a.getCustomerId()) + "\n" +
                         "Car Plate: " + a.getCarPlate() + "\n" +
                         "Technician: " + UserService.displayName(a.getTechnicianId()) + "\n" +
                         "Service: " + a.getServiceType() + " Service\n" +
                         "Date & Time: " + a.getDateTime().format(DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a")) + "\n" +
                         "Status: " + a.getStatus() + "\n\n" +
                         "--- Technician Notes ---\n" + (a.getTechnicianFeedback().isEmpty() ? "None" : a.getTechnicianFeedback()) + "\n\n" +
                         "--- Customer Comment ---\n" + (a.getCustomerComment().isEmpty() ? "None" : a.getCustomerComment());

        JTextArea ta = new JTextArea(details);
        ta.setEditable(false);
        ta.setFont(new Font("SansSerif", Font.PLAIN, 14));
        ta.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        ta.setBackground(new Color(248, 248, 248));
        
        JScrollPane scroll = new JScrollPane(ta);
        scroll.setPreferredSize(new Dimension(450, 350));
        JOptionPane.showMessageDialog(this, scroll, "Appointment Details", JOptionPane.PLAIN_MESSAGE);
    }
    
    // reassign assignment to another technician
    private void doReassign() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select an appointment first.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        int modelRow = table.convertRowIndexToModel(row);
        String apptId = (String) tableModel.getValueAt(modelRow, 0);
        Appointment a = AppointmentService.findById(apptId);
        if (a == null) return;

        // validation, cannot reassign closed or cancelled jobs
        if (a.getStatus().equals("COMPLETED") || a.getStatus().equals("PAID") || a.getStatus().equals("CANCELLED")) {
            JOptionPane.showMessageDialog(this, "You cannot reassign an appointment that is already " + a.getStatus().toLowerCase() + ".", "Action Denied", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // find available technicians
        List<User> availableTechs = AppointmentService.findAvailableTechnicians(a.getDateTime(), a.getDurationHours());
        
        // remove the current technician from the available list
        availableTechs.removeIf(u -> u.getUserId().equals(a.getTechnicianId()));

        if (availableTechs.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No other technicians are free during this time slot.", "Unavailable", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Build the dropdown options
        String[] options = new String[availableTechs.size()];
        for (int i = 0; i < availableTechs.size(); i++) {
            User u = availableTechs.get(i);
            options[i] = u.getName() + " (" + u.getUserId() + ")";
        }

        String choice = (String) JOptionPane.showInputDialog(this, "Select a new technician for " + apptId + ":", "Re-assign Technician", JOptionPane.QUESTION_MESSAGE, null, options, options[0]);
        
        if (choice != null) {
            String newTechId = choice.substring(choice.indexOf("(") + 1, choice.indexOf(")"));
            a.setTechnicianId(newTechId);
            AppointmentService.update(a);
            refreshTable();
            JOptionPane.showMessageDialog(this, "Appointment successfully re-assigned to " + choice + ".", "Success", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    // cancel an appointment
    private void doCancel() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select an appointment first.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        int modelRow = table.convertRowIndexToModel(row);
        String apptId = (String) tableModel.getValueAt(modelRow, 0);
        Appointment a = AppointmentService.findById(apptId);
        if (a == null) return;

        // validation, cannot cancel closed jobs
        if (a.getStatus().equals("COMPLETED") || a.getStatus().equals("PAID") || a.getStatus().equals("CANCELLED")) {
            JOptionPane.showMessageDialog(this, "You cannot cancel an appointment that is already " + a.getStatus().toLowerCase() + ".", "Action Denied", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to officially cancel appointment " + apptId + "?", "Confirm Cancellation", JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            a.setStatus("CANCELLED");
            AppointmentService.update(a);
            refreshTable();
            JOptionPane.showMessageDialog(this, "Appointment " + apptId + " has been cancelled.", "Success", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    // refresh the table
    private void refreshTable() {
        tableModel.setRowCount(0);
        for (Appointment a : AppointmentService.loadAll()) {
            tableModel.addRow(new Object[]{
                    a.getAppointmentId(),
                    UserService.displayName(a.getCustomerId()),
                    a.getCarPlate(), 
                    UserService.displayName(a.getTechnicianId()),
                    a.getServiceType(),
                    a.getDateTime().format(Appointment.DT_FORMAT), 
                    a.getStatus()
            });
        }
    }

    // for design button
    private JButton createModernButton(String text, boolean primary) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("SansSerif", Font.BOLD, 13));
        btn.setOpaque(true); btn.setContentAreaFilled(true); btn.setBorderPainted(false); btn.setFocusPainted(false);
        btn.setPreferredSize(new Dimension(170, 40)); // Adjusted to fit 4 buttons nicely
        if(primary) { btn.setBackground(new Color(30, 40, 55)); btn.setForeground(Color.WHITE); } 
        else { btn.setBackground(Color.WHITE); btn.setForeground(Color.DARK_GRAY); btn.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY)); btn.setBorderPainted(true); }
        return btn;
    }
}