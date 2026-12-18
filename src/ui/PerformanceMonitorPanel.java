package ui;

import model.Appointment;
import model.User;
import service.AppointmentService;
import service.UserService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;


// Manager
// appear in Performance Monitor page
// allow manager to view technician performance (completed task and hours logged)
public class PerformanceMonitorPanel extends JPanel {
    private final User me;
    private JTable table;
    private DefaultTableModel tableModel;

    public PerformanceMonitorPanel(User me) {
        this.me = me;
        initializeUI();
        calculatePerformance();
    }

    private void initializeUI() {
        setBackground(new Color(250, 250, 250));
        setLayout(new BorderLayout(0, 20));
        setBorder(new EmptyBorder(25, 30, 25, 30));

        JLabel lblTitle = new JLabel("Technician Performance Monitor");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 24));
        add(lblTitle, BorderLayout.NORTH);

        JPanel tableContainer = new JPanel(new BorderLayout(0, 15));
        tableContainer.setBackground(Color.WHITE);
        tableContainer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(230, 230, 230)),
                new EmptyBorder(20, 20, 20, 20)
        ));

        JLabel lblTableTitle = new JLabel("Staff Productivity Logs");
        lblTableTitle.setFont(new Font("SansSerif", Font.BOLD, 16));
        tableContainer.add(lblTableTitle, BorderLayout.NORTH);

        String[] cols = {"Technician ID", "Technician Name", "Completed Tasks", "Total Hours Logged"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        table = new JTable(tableModel);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setRowHeight(40);
        table.setFont(new Font("SansSerif", Font.PLAIN, 13));
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        table.getTableHeader().setBackground(new Color(242, 244, 247));

        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent me) {
                if (me.getClickCount() == 2) showTechBreakdown();
            }
        });

        tableContainer.add(new JScrollPane(table), BorderLayout.CENTER);
        add(tableContainer, BorderLayout.CENTER);

        JPanel bottomBar = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomBar.setBackground(new Color(250, 250, 250));
        JButton btnDetails = new JButton("View Detailed Breakdown");
        btnDetails.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnDetails.setOpaque(true); btnDetails.setContentAreaFilled(true); btnDetails.setBorderPainted(false);
        btnDetails.setBackground(new Color(30, 40, 55)); btnDetails.setForeground(Color.WHITE);
        btnDetails.setPreferredSize(new Dimension(200, 40));
        btnDetails.addActionListener(e -> showTechBreakdown());
        
        bottomBar.add(btnDetails);
        add(bottomBar, BorderLayout.SOUTH);
    }

    // calculate performance
    private void calculatePerformance() {
        tableModel.setRowCount(0);
        Map<String, Integer> taskCount = new HashMap<>();
        Map<String, Double> hoursCount = new HashMap<>();

        for (Appointment a : AppointmentService.loadAll()) {
            if (a.isCompletedOrPaid() && a.getTechnicianId() != null && !a.getTechnicianId().isEmpty()) {
                String techId = a.getTechnicianId();
                taskCount.put(techId, taskCount.getOrDefault(techId, 0) + 1);
                hoursCount.put(techId, hoursCount.getOrDefault(techId, 0.0) + a.getDurationHours());
            }
        }

        for (String techId : taskCount.keySet()) {
            tableModel.addRow(new Object[]{
                    techId, UserService.displayName(techId), taskCount.get(techId), hoursCount.get(techId)
            });
        }
    }

    // show a dialog of job detail breakdown
    private void showTechBreakdown() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a technician to view.", "Notice", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String techId = (String) tableModel.getValueAt(table.convertRowIndexToModel(row), 0);
        String techName = (String) tableModel.getValueAt(table.convertRowIndexToModel(row), 1);

        StringBuilder sb = new StringBuilder();
        sb.append("Detailed Job Log for: ").append(techName).append("\n");
        sb.append("==================================================\n\n");

        for (Appointment a : AppointmentService.findByTechnician(techId)) {
            if (a.isCompletedOrPaid()) {
                sb.append("Job ID:   ").append(a.getAppointmentId()).append("\n");
                sb.append("Date:     ").append(a.getDateTime().format(DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a"))).append("\n");
                sb.append("Service:  ").append(a.getServiceType()).append("\n");
                sb.append("Duration: ").append(a.getDurationHours()).append(" Hour(s)\n");
                sb.append("Customer: ").append(UserService.displayName(a.getCustomerId())).append("\n");
                sb.append("Car Plate: ").append(a.getCarPlate()).append("\n");
                sb.append("--------------------------------------------------\n");
            }
        }

        JTextArea ta = new JTextArea(sb.toString());
        ta.setEditable(false);
        ta.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        JScrollPane sp = new JScrollPane(ta);
        sp.setPreferredSize(new Dimension(450, 400));
        JOptionPane.showMessageDialog(this, sp, "Technician Breakdown", JOptionPane.PLAIN_MESSAGE);
    }
}