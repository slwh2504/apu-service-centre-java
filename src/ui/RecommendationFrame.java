package ui;

import model.Appointment;
import model.Customer;
import model.Inspection;
import service.AppointmentService;
import service.InspectionService;
import service.PaymentService;
import service.UserService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;


// Customer
// appear in My Maintenance page
// allow user to view their summary stats
public class RecommendationFrame extends JPanel {

    private final Customer me;

    private JLabel lblTitle;
    private JComboBox<String> cbCars; 
    private JLabel valName;
    private JLabel valMemberSince;
    private JLabel valServices;
    private JLabel valTotalSpent;
    private JLabel valLastService;
    private JLabel valNextService;
    private JLabel valDaysUntil;
    private JTextArea taReport;
    private JButton btnRefresh;

    public RecommendationFrame(Customer me) {
        this.me = me;
        initializeUI();
        populateCars();
        refreshData();
    }

    private void initializeUI() {
        setBackground(new Color(250, 250, 250));
        setLayout(new BorderLayout(0, 15));
        setBorder(new EmptyBorder(15, 20, 15, 20));

        JPanel topContainer = new JPanel(new BorderLayout(0, 15));
        topContainer.setBackground(new Color(250, 250, 250));
        
        lblTitle = new JLabel("My Maintenance Profile");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 24));
        topContainer.add(lblTitle, BorderLayout.WEST);

        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        filterPanel.setBackground(new Color(250, 250, 250));
        JLabel lblFilter = new JLabel("Select Vehicle: ");
        lblFilter.setFont(new Font("SansSerif", Font.BOLD, 14));
        cbCars = new JComboBox<>();
        cbCars.setFont(new Font("SansSerif", Font.PLAIN, 14));
        cbCars.addActionListener(e -> refreshData()); 
        filterPanel.add(lblFilter);
        filterPanel.add(cbCars);
        topContainer.add(filterPanel, BorderLayout.EAST);

        JPanel adBanner = new JPanel(new BorderLayout());
        adBanner.setBackground(new Color(25, 80, 150));
        adBanner.setBorder(new EmptyBorder(15, 20, 15, 20));
        
        JLabel adText = new JLabel("⚡ APU-ASC AUTOMATIVE SERVICE CENTRE");
        adText.setForeground(Color.WHITE);
        adText.setFont(new Font("SansSerif", Font.BOLD, 14));
        adText.setHorizontalAlignment(SwingConstants.CENTER);
        adBanner.add(adText, BorderLayout.CENTER);
        
        topContainer.add(adBanner, BorderLayout.SOUTH);
        
        add(topContainer, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new GridLayout(1, 2, 20, 0));
        centerPanel.setBackground(new Color(250, 250, 250));

        JPanel statsPanel = new JPanel(new GridLayout(4, 2, 10, 10));
        statsPanel.setBackground(new Color(250, 250, 250));

        valName = new JLabel();
        valMemberSince = new JLabel();
        valServices = new JLabel();
        valTotalSpent = new JLabel();
        valLastService = new JLabel();
        valNextService = new JLabel();
        valDaysUntil = new JLabel();

        statsPanel.add(createStatBox("Customer ID", valName));
        statsPanel.add(createStatBox("Member Since", valMemberSince));
        statsPanel.add(createStatBox("Services Completed", valServices));
        statsPanel.add(createStatBox("Total Spent", valTotalSpent));
        statsPanel.add(createStatBox("Last Service", valLastService));
        statsPanel.add(createStatBox("Next Recommended", valNextService));
        
        JPanel daysBox = createStatBox("Status / Days Until Next Service", valDaysUntil);
        valDaysUntil.setForeground(new Color(220, 50, 50)); 
        statsPanel.add(daysBox);

        centerPanel.add(statsPanel);

        JPanel reportPanel = new JPanel(new BorderLayout(0, 10));
        reportPanel.setBackground(Color.WHITE);
        reportPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(230, 230, 230)),
                new EmptyBorder(15, 15, 15, 15)
        ));
        
        JLabel lblReport = new JLabel("Latest Technician Inspection");
        lblReport.setFont(new Font("SansSerif", Font.BOLD, 16));
        reportPanel.add(lblReport, BorderLayout.NORTH);
        
        taReport = new JTextArea();
        taReport.setEditable(false);
        taReport.setFont(new Font("Monospaced", Font.PLAIN, 13));
        taReport.setBackground(Color.WHITE);
        
        JScrollPane reportScroll = new JScrollPane(taReport);
        reportScroll.setBorder(null); 
        reportPanel.add(reportScroll, BorderLayout.CENTER);

        centerPanel.add(reportPanel);
        
        add(centerPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBackground(new Color(250, 250, 250));

        btnRefresh = new JButton("Refresh Data");
        btnRefresh.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnRefresh.setOpaque(true);
        btnRefresh.setContentAreaFilled(true);
        btnRefresh.setBorderPainted(false);
        btnRefresh.setFocusPainted(false);
        btnRefresh.setBackground(new Color(30, 40, 55)); 
        btnRefresh.setForeground(Color.WHITE);
        btnRefresh.setPreferredSize(new Dimension(150, 40));
        
        btnRefresh.addActionListener(e -> refreshData());
        
        buttonPanel.add(btnRefresh);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private JPanel createStatBox(String title, JLabel valueLabel) {
        JPanel box = new JPanel(new GridLayout(2, 1));
        box.setBackground(Color.WHITE);
        box.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(230, 230, 230)),
                new EmptyBorder(10, 15, 10, 15)
        ));
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        titleLabel.setForeground(new Color(120, 120, 120));
        valueLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        valueLabel.setForeground(new Color(40, 40, 40));
        box.add(titleLabel);
        box.add(valueLabel);
        return box;
    }
    
    // car drop down
    private void populateCars() {
        cbCars.addItem("All Vehicles");
        String carsStr = me.getRegisteredCars();
        if (carsStr != null && !carsStr.isEmpty()) {
            String[] cars = carsStr.split(",");
            for (String car : cars) {
                if (!car.trim().isEmpty()) cbCars.addItem(car.trim());
            }
        }
    }

    // refresh all data with live data from text file
    private void refreshData() {
        valName.setText(me.getName() + " (" + me.getUserId() + ")");
        List<Appointment> mine = AppointmentService.findByCustomer(me.getUserId());
        
        String selectedCar = (String) cbCars.getSelectedItem();
        if (selectedCar != null && !selectedCar.equals("All Vehicles")) {
            mine = mine.stream().filter(a -> a.getCarPlate().equals(selectedCar)).collect(Collectors.toList());
        }
        
        LocalDateTime earliest = null;
        LocalDateTime latestCompleted = null;
        int serviceCount = 0;
        double totalSpent = 0.0;
        
        for (Appointment a : mine) {
            if (earliest == null || a.getDateTime().isBefore(earliest)) {
                earliest = a.getDateTime();
            }
            
            if (a.getStatus().equals("COMPLETED") || a.getStatus().equals("PAID")) {
                serviceCount++;
                if (latestCompleted == null || a.getDateTime().isAfter(latestCompleted)) {
                    latestCompleted = a.getDateTime();
                }
                
                // add up money spent for this specific filtered appointment
                model.Payment pay = PaymentService.findByAppointment(a.getAppointmentId());
                if(pay != null) totalSpent += pay.getAmount();
            }
        }

        DateTimeFormatter dateFmt = DateTimeFormatter.ofPattern("dd MMM yyyy");
        valMemberSince.setText(earliest == null ? "—" : earliest.format(dateFmt));
        valServices.setText(String.valueOf(serviceCount));
        valTotalSpent.setText(String.format("RM %.2f", totalSpent));

        if (latestCompleted == null) {
            valLastService.setText("—");
            valNextService.setText("—");
            valDaysUntil.setText("No services yet");
        } else {
            LocalDate next = latestCompleted.toLocalDate().plusMonths(6);
            valLastService.setText(latestCompleted.format(dateFmt));
            valNextService.setText(next.format(dateFmt));
            long days = Duration.between(LocalDate.now().atStartOfDay(), next.atStartOfDay()).toDays();
            String hint;
            if (days < 0) {
                hint = String.format("%d Days (Overdue!)", Math.abs(days));
                valDaysUntil.setForeground(new Color(220, 50, 50)); 
            } else if (days < 30) {
                hint = days + " Days (Due Soon)";
                valDaysUntil.setForeground(new Color(220, 120, 0)); 
            } else {
                hint = days + " Days";
                valDaysUntil.setForeground(new Color(40, 150, 80)); 
            }
            valDaysUntil.setText(hint);
        }

        // find the latest active to display
        StringBuilder sb = new StringBuilder();
        Appointment displayAppt = null;
        for (Appointment a : mine) {
            if (a.getStatus().equals("IN_PROGRESS") || a.getStatus().equals("COMPLETED") || a.getStatus().equals("PAID")) {
                if (displayAppt == null || a.getDateTime().isAfter(displayAppt.getDateTime())) {
                    displayAppt = a;
                }
            }
        }
        
        if (displayAppt == null) {
            sb.append("No active or completed service history found on your account.");
        } else {
            Inspection ins = InspectionService.findByAppointment(displayAppt.getAppointmentId());
            sb.append("Ref ID:     ").append(displayAppt.getAppointmentId()).append("\n");
            sb.append("Vehicle:    ").append(displayAppt.getCarPlate()).append("\n"); 
            sb.append("Service:    ").append(displayAppt.getServiceType()).append("\n");
            sb.append("Date:       ").append(displayAppt.getDateTime().format(DateTimeFormatter.ofPattern("dd/MM/yyyy hh:mm a"))).append("\n");
            sb.append("Technician: ").append(UserService.displayName(displayAppt.getTechnicianId())).append("\n");
            sb.append("--------------------------------------\n\n");
            
            if (ins == null) {
                sb.append("Inspection report is pending or unavailable.\n");
            } else {
                sb.append("STATUS: ").append(ins.getStatus().toUpperCase()).append("\n");
                sb.append("Health Score: ").append(ins.getCheckedCount()).append("/").append(ins.getTotalItems()).append(" checks passed\n\n");
                sb.append(item(ins.isEngineOil(),    "Engine Oil & Filter"));
                sb.append(item(ins.isBrakes(),       "Brake Pads & Fluid"));
                sb.append(item(ins.isTires(),        "Tire Tread & Pressure"));
                sb.append(item(ins.isBattery(),      "Battery Health"));
                sb.append(item(ins.isAirFilter(),    "Cabin & Engine Air Filter"));
                sb.append(item(ins.isLights(),       "Exterior Lighting"));
                sb.append(item(ins.isCoolant(),      "Radiator Coolant"));
                sb.append(item(ins.isTransmission(), "Transmission Fluid"));
                sb.append("\nTechnician Notes:\n");
                sb.append(ins.getNotes().isEmpty() ? "No additional notes / Pending." : ins.getNotes());
            }
        }
        taReport.setText(sb.toString());
        taReport.setCaretPosition(0);
    }

    private static String item(boolean done, String name) {
        return String.format(" [%s] %s%n", done ? "✓" : " ", name);
    }
}