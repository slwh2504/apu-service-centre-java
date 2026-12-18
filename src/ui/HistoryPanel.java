package ui;

import model.*;
import service.AppointmentService;
import service.InspectionService;
import service.PaymentService;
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

// Customer
// appears in Service History page
// allow customer to check service and payment history
public class HistoryPanel extends JPanel {

    private final Customer me;

    private JPanel topBarPanel;
    private JLabel lblTitle;
    private JTextField tfSearch;
    private JButton btnFilter;

    private JScrollPane tableScroll;
    private JTable table;
    private DefaultTableModel tableModel;
    private TableRowSorter<DefaultTableModel> rowSorter;

    private JPanel buttonPanel;
    private JButton btnViewDetails; 
    private JButton btnReceipt;
    private JButton btnRefresh;

    public HistoryPanel(Customer me) {
        this.me = me;
        initializeUI();
        refreshTable();

        btnRefresh.addActionListener(e -> {
            refreshTable();
            tfSearch.setText("Search...");
            tfSearch.setForeground(Color.GRAY);
            rowSorter.setRowFilter(null);
        });
        btnViewDetails.addActionListener(e -> doShowDetails()); 
        btnReceipt.addActionListener(e -> doShowReceipt());
        btnFilter.addActionListener(e -> applyFilter());

        // double click to view detail info
        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent me) {
                if (me.getClickCount() == 2) {
                    doShowDetails(); 
                }
            }
        });
    }

    private void initializeUI() {
        setBackground(new Color(250, 250, 250));
        setLayout(new BorderLayout(0, 15));
        setBorder(new EmptyBorder(20, 20, 20, 20));

        // top bar, title and search
        topBarPanel = new JPanel();
        topBarPanel.setBackground(new Color(250, 250, 250));
        topBarPanel.setLayout(new BorderLayout());

        lblTitle = new JLabel("My Service & Payment History");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 22));
        topBarPanel.add(lblTitle, BorderLayout.WEST);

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

        // filter button
        btnFilter = new JButton("Filter");
        styleModernButton(btnFilter, new Dimension(90, 30));
        rightTopPanel.add(btnFilter);

        topBarPanel.add(rightTopPanel, BorderLayout.EAST);
        add(topBarPanel, BorderLayout.NORTH);

        // table 
        String[] columns = {"Appt ID", "Car Plate", "Service", "Date / Time", "Status",
                "Technician", "Counter Staff", "Amount Paid"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);

        rowSorter = new TableRowSorter<>(tableModel);
        table.setRowSorter(rowSorter);

        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setRowHeight(40);
        table.setFont(new Font("SansSerif", Font.PLAIN, 13));
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));
        table.getTableHeader().setBackground(new Color(242, 244, 247));

        tableScroll = new JScrollPane(table);
        tableScroll.getViewport().setBackground(Color.WHITE);
        tableScroll.setBorder(BorderFactory.createLineBorder(new Color(230, 230, 230)));
        add(tableScroll, BorderLayout.CENTER);

        // bottom buttons
        buttonPanel = new JPanel();
        buttonPanel.setBackground(new Color(250, 250, 250));
        buttonPanel.setLayout(new FlowLayout(FlowLayout.RIGHT, 15, 0)); 
        
        btnViewDetails = new JButton("View Details & Inspection");
        styleModernButton(btnViewDetails, new Dimension(210, 40));
        buttonPanel.add(btnViewDetails);

        btnReceipt = new JButton("View Official Receipt");
        styleModernButton(btnReceipt, new Dimension(170, 40));
        buttonPanel.add(btnReceipt);
        
        btnRefresh = new JButton("Refresh");
        styleModernButton(btnRefresh, new Dimension(100, 40));
        buttonPanel.add(btnRefresh);
        
        add(buttonPanel, BorderLayout.SOUTH);
    }

    // button designs
    private void styleModernButton(JButton button, Dimension size) {
        button.setFont(new Font("SansSerif", Font.BOLD, 13));
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setBackground(new Color(30, 40, 55)); 
        button.setForeground(Color.WHITE);
        button.setPreferredSize(size);
    }

    // load all appointment and fill in the table
    private void refreshTable() {
        tableModel.setRowCount(0);
        for (Appointment a : AppointmentService.findByCustomer(me.getUserId())) {
            Payment pay = PaymentService.findByAppointment(a.getAppointmentId());
            tableModel.addRow(new Object[]{
                    a.getAppointmentId(),
                    a.getCarPlate(),
                    a.getServiceType() + " Service",
                    a.getDateTime().format(Appointment.DT_FORMAT),
                    a.getStatus(),
                    UserService.displayName(a.getTechnicianId()),
                    UserService.displayName(a.getCounterStaffId()),
                    pay == null ? "-" : String.format("RM %.2f", pay.getAmount())
            });
        }
    }

    // filter to table
    private void applyFilter() {
        String text = tfSearch.getText().trim();
        if (text.isEmpty() || text.equals("Search...")) {
            rowSorter.setRowFilter(null);
        } else {
            rowSorter.setRowFilter(RowFilter.regexFilter("(?i)" + text));
        }
    }

    // show full details for the appointment
    private void doShowDetails() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select an appointment first.",
                    "Notice", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int modelRow = table.convertRowIndexToModel(row);
        String apptId = (String) tableModel.getValueAt(modelRow, 0);
        Appointment a = AppointmentService.findById(apptId);
        
        if (a == null) return;

        Inspection ins = InspectionService.findByAppointment(apptId);
        
        StringBuilder sb = new StringBuilder();
        sb.append("=== APPOINTMENT DETAILS ===\n\n");
        sb.append(String.format("%-15s %s\n", "Ref ID:", a.getAppointmentId()));
        sb.append(String.format("%-15s %s\n", "Vehicle Plate:", a.getCarPlate())); 
        sb.append(String.format("%-15s %s\n", "Service Type:", a.getServiceType()));
        sb.append(String.format("%-15s %s\n", "Date & Time:", a.getDateTime().format(Appointment.DT_FORMAT)));
        sb.append(String.format("%-15s %s\n", "Status:", a.getStatus()));
        sb.append(String.format("%-15s %s\n", "Technician:", UserService.displayName(a.getTechnicianId())));
        sb.append(String.format("%-15s %s\n", "Counter Staff:", UserService.displayName(a.getCounterStaffId())));
        
        sb.append("\n=== TECHNICIAN FEEDBACK ===\n");
        String techFb = a.getTechnicianFeedback();
        sb.append(techFb != null && !techFb.isEmpty() ? techFb : "No feedback provided by technician.");
        
        sb.append("\n\n=== CUSTOMER COMMENT ===\n");
        String custFb = a.getCustomerComment();
        sb.append(custFb != null && !custFb.isEmpty() ? custFb : "No comment left by you.");
        
        sb.append("\n\n=== VEHICLE INSPECTION ===\n");
        if (ins == null) {
            sb.append("No inspection report is available for this job.\n");
        } else {
            sb.append("Inspection Status: ").append(ins.getStatus()).append("\n");
            sb.append("Health Score: ").append(ins.getCheckedCount()).append("/8 items passed\n\n");
            sb.append(item(ins.isEngineOil(), "Engine Oil"));
            sb.append(item(ins.isBrakes(), "Brakes"));
            sb.append(item(ins.isTires(), "Tires"));
            sb.append(item(ins.isBattery(), "Battery"));
            sb.append(item(ins.isAirFilter(), "Air Filter"));
            sb.append(item(ins.isLights(), "Lights"));
            sb.append(item(ins.isCoolant(), "Coolant"));
            sb.append(item(ins.isTransmission(), "Transmission Fluid"));
            

        }
        
        JTextArea ta = new JTextArea(sb.toString());
        ta.setEditable(false);
        ta.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        ta.setBackground(new Color(248, 249, 250));
        ta.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        JScrollPane sp = new JScrollPane(ta);
        sp.setPreferredSize(new Dimension(460, 520));
        sp.setBorder(BorderFactory.createLineBorder(new Color(215, 215, 215)));
        
        JOptionPane.showMessageDialog(this, sp, "Service Details — " + a.getAppointmentId(), JOptionPane.PLAIN_MESSAGE);
    }
    
    // format checklist item with checkmark
    private String item(boolean done, String name) {
        return String.format(" [%s] %s\n", done ? "✓" : " ", name);
    }

    // show receipt for selected appointment
    private void doShowReceipt() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select an appointment first.",
                    "Notice", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int modelRow = table.convertRowIndexToModel(row);
        String apptId = (String) tableModel.getValueAt(modelRow, 0);
        Appointment a = AppointmentService.findById(apptId);
        Payment pay = PaymentService.findByAppointment(apptId);
        
        if (pay == null) {
            JOptionPane.showMessageDialog(this, "No payment recorded yet for this appointment.",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        String receipt = pay.generateReceipt(
                UserService.displayName(a.getCustomerId()),
                UserService.displayName(a.getTechnicianId()),
                UserService.displayName(a.getCounterStaffId()),
                a.getServiceType(), a.getCarPlate());

        JTextArea ta = new JTextArea(receipt);
        ta.setEditable(false);
        ta.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        ta.setBackground(new Color(248, 249, 250));
        ta.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JScrollPane sp = new JScrollPane(ta);
        sp.setPreferredSize(new Dimension(440, 400));
        sp.setBorder(BorderFactory.createLineBorder(new Color(215, 215, 215)));
        
        JOptionPane.showMessageDialog(this, sp, "Official Receipt", JOptionPane.PLAIN_MESSAGE);
    }
}