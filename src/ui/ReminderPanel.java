package ui;

import model.Appointment;
import service.AppointmentService;
import service.UserService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.Duration;
import java.time.LocalDateTime;


// Staff
// appear in Reminders page
// allow staff to view upcoming appointments and remind customer to pick up their car (not working on customer side, just want to simulate staff will text customer by their phone)
public class ReminderPanel extends JPanel {

    private JTable upcomingTable;
    private DefaultTableModel upcomingModel;
    private JTable readyTable;
    private DefaultTableModel readyModel;

    public ReminderPanel() {
        initializeUI();
        refreshAll();
    }

    private void initializeUI() {
        setBackground(new Color(250, 250, 250));
        setLayout(new BorderLayout(0, 20));
        setBorder(new EmptyBorder(25, 30, 25, 30));

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(new Color(250, 250, 250));
        JLabel lblTitle = new JLabel("Automatic Service Reminder System");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 24));
        topBar.add(lblTitle, BorderLayout.WEST);
        add(topBar, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("SansSerif", Font.BOLD, 14));

        // upcoming tab
        JPanel upcomingPanel = new JPanel(new BorderLayout());
        upcomingPanel.setBackground(Color.WHITE);
        String[] upCols = {"Appt ID", "Customer", "Service", "Date / Time", "Hours From Now", "Technician"};
        upcomingModel = new DefaultTableModel(upCols, 0) { @Override public boolean isCellEditable(int r, int c) { return false; } };
        upcomingTable = new JTable(upcomingModel);
        styleTable(upcomingTable);
        
        upcomingPanel.add(new JScrollPane(upcomingTable), BorderLayout.CENTER);
        
        JPanel upBottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        upBottom.setBackground(Color.WHITE);
        JButton btnPopupAll = createModernButton("Show Upcoming Popup", true);
        btnPopupAll.addActionListener(e -> showUpcomingPopup());
        upBottom.add(btnPopupAll);
        upcomingPanel.add(upBottom, BorderLayout.SOUTH);
        
        tabs.addTab("Upcoming (next 24h)", upcomingPanel);

        // ready tab
        JPanel readyPanel = new JPanel(new BorderLayout());
        readyPanel.setBackground(Color.WHITE);
        String[] rdCols = {"Appt ID", "Customer", "Service", "Completed On", "Technician", "Phone"};
        readyModel = new DefaultTableModel(rdCols, 0) { @Override public boolean isCellEditable(int r, int c) { return false; } };
        readyTable = new JTable(readyModel);
        styleTable(readyTable);
        
        readyPanel.add(new JScrollPane(readyTable), BorderLayout.CENTER);
        
        JPanel rdBottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        rdBottom.setBackground(Color.WHITE);
        JButton btnNotifyReady = createModernButton("Notify Customer of Pickup", true);
        btnNotifyReady.addActionListener(e -> notifyReady());
        rdBottom.add(btnNotifyReady);
        readyPanel.add(rdBottom, BorderLayout.SOUTH);
        
        tabs.addTab("Ready for Pickup", readyPanel);

        add(tabs, BorderLayout.CENTER);

        JPanel bottomBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        bottomBar.setBackground(new Color(250, 250, 250));
        JButton btnRefresh = createModernButton("Refresh System", false);
        btnRefresh.addActionListener(e -> refreshAll());
        bottomBar.add(btnRefresh);
        add(bottomBar, BorderLayout.SOUTH);
    }

    private void styleTable(JTable t) {
        t.setShowGrid(false);
        t.setRowHeight(40);
        t.setFont(new Font("SansSerif", Font.PLAIN, 13));
        t.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        t.getTableHeader().setBackground(new Color(242, 244, 247));
    }

    private void refreshAll() {
        refreshUpcoming();
        refreshReady();
    }

    // refresh upcoming appointment table
    private void refreshUpcoming() {
        upcomingModel.setRowCount(0);
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime limit = now.plusHours(24);
        for (Appointment a : AppointmentService.loadAll()) {
            if (!Appointment.STATUS_SCHEDULED.equals(a.getStatus())) continue;
            LocalDateTime t = a.getDateTime();
            if (t.isAfter(now) && t.isBefore(limit)) {
                long hours = Duration.between(now, t).toHours();
                upcomingModel.addRow(new Object[]{
                        a.getAppointmentId(), UserService.displayName(a.getCustomerId()), a.getServiceType(),
                        t.format(Appointment.DT_FORMAT), hours + " h", UserService.displayName(a.getTechnicianId())
                });
            }
        }
    }

    // refresh ready for pickup table
    private void refreshReady() {
        readyModel.setRowCount(0);
        for (Appointment a : AppointmentService.loadAll()) {
            if (!Appointment.STATUS_COMPLETED.equals(a.getStatus())) continue;
            String phone = "";
            model.User cust = UserService.findById(a.getCustomerId());
            if (cust != null) phone = cust.getPhone();
            readyModel.addRow(new Object[]{
                    a.getAppointmentId(), UserService.displayName(a.getCustomerId()), a.getServiceType(),
                    a.getDateTime().format(Appointment.DT_FORMAT), UserService.displayName(a.getTechnicianId()), phone
            });
        }
    }

    // show popup notification with upcoming appointment
    private void showUpcomingPopup() {
        if (upcomingModel.getRowCount() == 0) { JOptionPane.showMessageDialog(this, "No appointments in the next 24 hours.", "Reminders", JOptionPane.INFORMATION_MESSAGE); return; }
        StringBuilder sb = new StringBuilder("UPCOMING APPOINTMENTS (next 24h):\n\n");
        for (int r = 0; r < upcomingModel.getRowCount(); r++) {
            sb.append("  • ").append(upcomingModel.getValueAt(r, 3)).append("  —  ").append(upcomingModel.getValueAt(r, 1)).append("  (").append(upcomingModel.getValueAt(r, 2)).append(")\n");
        }
        JOptionPane.showMessageDialog(this, sb.toString(), "🔔 Service Reminder", JOptionPane.INFORMATION_MESSAGE);
    }

    // simulate sending SNS notification to customer
    private void notifyReady() {
        int row = readyTable.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Pick an appointment from the 'Ready for Pickup' tab first.", "Error", JOptionPane.ERROR_MESSAGE); return; }
        String apptId  = (String) readyModel.getValueAt(row, 0);
        String custDsp = (String) readyModel.getValueAt(row, 1);
        String phone   = (String) readyModel.getValueAt(row, 5);

        String message = String.format("📱 Simulated SMS sent\n\nTo: %s\nPhone: %s\n\n\"Dear customer, your vehicle service (Appointment %s) is ready for pickup at APU Automotive Service Centre. Please collect at your earliest convenience.\"", custDsp, phone, apptId);
        JOptionPane.showMessageDialog(this, message, "✓ Notification Sent", JOptionPane.INFORMATION_MESSAGE);
    }

    private JButton createModernButton(String text, boolean primary) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("SansSerif", Font.BOLD, 13));
        btn.setOpaque(true); btn.setContentAreaFilled(true); btn.setBorderPainted(false); btn.setFocusPainted(false);
        btn.setPreferredSize(new Dimension(200, 40));
        if(primary) { btn.setBackground(new Color(30, 40, 55)); btn.setForeground(Color.WHITE); } 
        else { btn.setBackground(Color.WHITE); btn.setForeground(Color.DARK_GRAY); btn.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY)); btn.setBorderPainted(true); }
        return btn;
    }
}