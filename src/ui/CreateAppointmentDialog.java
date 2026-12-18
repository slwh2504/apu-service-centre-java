package ui;

import model.*;
import service.AppointmentService;
import service.UserService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

// Staff
// appear after user click "Create Appointment" in Appointment page
// let staff to create a new appointment
public class CreateAppointmentDialog extends JDialog {

    private final CounterStaff me;
    private final Runnable onCreated;

    private JComboBox<UserItem> cbCustomer;
    private JComboBox<String> cbCarPlate; 
    private JComboBox<String> cbService;
    
    private JComboBox<String> cbDay;
    private JComboBox<String> cbMonth;
    private JComboBox<String> cbYear;
    
    private JComboBox<String> timeCombo;
    private JComboBox<UserItem> cbTechnician;

    public CreateAppointmentDialog(CounterStaff me, Runnable onCreated) {
        this.me = me;
        this.onCreated = onCreated;
        initializeUI();
        
        cbCustomer.addActionListener(e -> {
            cbCarPlate.removeAllItems(); 
            UserItem item = (UserItem) cbCustomer.getSelectedItem();
            
            if (item != null && item.user instanceof Customer) {
                String carsStr = ((Customer) item.user).getRegisteredCars();
                if (carsStr != null && !carsStr.trim().isEmpty()) {
                    // split the comma-separated string and add each car to the dropdown
                    String[] cars = carsStr.split(",");
                    for (String car : cars) {
                        if (!car.trim().isEmpty()) {
                            cbCarPlate.addItem(car.trim());
                        }
                    }
                }
                
                // Safeguard if customer has no cars
                if (cbCarPlate.getItemCount() == 0) {
                    cbCarPlate.addItem("-- No Cars Registered --");
                }
            }
        });

        populateCustomers(); // load all customer in dropdown
        prefillDateTime(); // set default time to tomorrow 9am
        
        if (cbCustomer.getItemCount() > 0) {
            cbCustomer.setSelectedIndex(0); 
        }
    }

    private void initializeUI() {
        setTitle("Create Appointment");
        setModalityType(ModalityType.APPLICATION_MODAL); 
        setSize(480, 580); 
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(0, 15));
        mainPanel.setBorder(new EmptyBorder(20, 30, 20, 30));
        mainPanel.setBackground(Color.WHITE);
        setContentPane(mainPanel);

        JLabel lblTitle = new JLabel("New Appointment");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 24));
        mainPanel.add(lblTitle, BorderLayout.NORTH);
        
        JPanel formPanel = new JPanel(new GridLayout(5, 1, 0, 15));
        formPanel.setBackground(Color.WHITE);

        // customer row
        cbCustomer = new JComboBox<>();
        cbCustomer.setFont(new Font("SansSerif", Font.PLAIN, 14));
        formPanel.add(createFormRow("Select Customer:", cbCustomer));
        
        // car plate dropdown
        cbCarPlate = new JComboBox<>();
        cbCarPlate.setFont(new Font("SansSerif", Font.PLAIN, 14));
        cbCarPlate.setEditable(false); 
        cbCarPlate.setBackground(Color.WHITE);
        formPanel.add(createFormRow("Select Car Plate:", cbCarPlate)); 

        // service row
        cbService = new JComboBox<>(new String[]{Appointment.SERVICE_NORMAL, Appointment.SERVICE_MAJOR});
        cbService.setFont(new Font("SansSerif", Font.PLAIN, 14));
        formPanel.add(createFormRow("Service Type:", cbService));

        JPanel dateTimePanel = new JPanel(new GridLayout(1, 2, 10, 0));
        dateTimePanel.setBackground(Color.WHITE);

        JPanel datePanel = new JPanel(new GridLayout(1, 3, 5, 0));
        datePanel.setBackground(Color.WHITE);

        // day (01-31)
        String[] days = new String[31];
        for (int i = 0; i < 31; i++) days[i] = String.format("%02d", i + 1);
        cbDay = new JComboBox<>(days);
        cbDay.setFont(new Font("SansSerif", Font.PLAIN, 14));
        cbDay.setBackground(Color.WHITE);

        // month (01-12)
        String[] months = {"01", "02", "03", "04", "05", "06", "07", "08", "09", "10", "11", "12"};
        cbMonth = new JComboBox<>(months);
        cbMonth.setFont(new Font("SansSerif", Font.PLAIN, 14));
        cbMonth.setBackground(Color.WHITE);

        // year
        int currentYear = LocalDate.now().getYear();
        String[] years = {String.valueOf(currentYear), String.valueOf(currentYear + 1)};
        cbYear = new JComboBox<>(years);
        cbYear.setFont(new Font("SansSerif", Font.PLAIN, 14));
        cbYear.setBackground(Color.WHITE);

        datePanel.add(cbDay);
        datePanel.add(cbMonth);
        datePanel.add(cbYear);

        String[] timeSlots = {
            "09:00", "09:30", "10:00", "10:30", "11:00", "11:30", 
            "12:00", "12:30", "13:00", "13:30", "14:00", "14:30", 
            "15:00", "15:30", "16:00", "16:30", "17:00"
        };
        timeCombo = new JComboBox<>(timeSlots);
        timeCombo.setFont(new Font("SansSerif", Font.PLAIN, 14));
        timeCombo.setBackground(Color.WHITE);

        dateTimePanel.add(datePanel);
        dateTimePanel.add(timeCombo);
        
        formPanel.add(createFormRow("Date (DD-MM-YYYY) & Time:", dateTimePanel));

        // technician row and find available button
        cbTechnician = new JComboBox<>();
        cbTechnician.setFont(new Font("SansSerif", Font.PLAIN, 14));
        cbTechnician.addItem(new UserItem(null));

        JPanel techContainer = new JPanel(new BorderLayout(0, 5));
        techContainer.setBackground(Color.WHITE);

        JPanel techHeader = new JPanel(new BorderLayout());
        techHeader.setBackground(Color.WHITE);
        
        JLabel lblTech = new JLabel("Assign Technician:");
        lblTech.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblTech.setForeground(Color.DARK_GRAY);
        techHeader.add(lblTech, BorderLayout.WEST);

        JButton btnFindTech = new JButton("🔍 Find Available");
        btnFindTech.setFont(new Font("SansSerif", Font.BOLD, 11));
        btnFindTech.setBackground(new Color(240, 245, 250));
        btnFindTech.setForeground(new Color(30, 40, 55));
        btnFindTech.setBorder(BorderFactory.createLineBorder(new Color(200, 210, 220)));
        btnFindTech.setFocusPainted(false);
        btnFindTech.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnFindTech.setPreferredSize(new Dimension(130, 25));
        btnFindTech.addActionListener(e -> doFindTechnicians());
        
        techHeader.add(btnFindTech, BorderLayout.EAST);

        techContainer.add(techHeader, BorderLayout.NORTH);
        techContainer.add(cbTechnician, BorderLayout.CENTER);
        formPanel.add(techContainer);

        mainPanel.add(formPanel, BorderLayout.CENTER);

        // bottom button
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBackground(Color.WHITE);
        
        JButton btnCreate = new JButton("Schedule Booking");
        btnCreate.setFont(new Font("SansSerif", Font.BOLD, 14));
        btnCreate.setOpaque(true);
        btnCreate.setContentAreaFilled(true);
        btnCreate.setBorderPainted(false);
        btnCreate.setFocusPainted(false);
        btnCreate.setBackground(new Color(30, 40, 55));
        btnCreate.setForeground(Color.WHITE);
        btnCreate.setPreferredSize(new Dimension(180, 45));
        btnCreate.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnCreate.addActionListener(e -> doCreate());
        
        buttonPanel.add(btnCreate);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
    }

    private JPanel createFormRow(String title, JComponent input) {
        JPanel p = new JPanel(new BorderLayout(0, 5));
        p.setBackground(Color.WHITE);
        
        JLabel lbl = new JLabel(title);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 13));
        lbl.setForeground(Color.DARK_GRAY);
        p.add(lbl, BorderLayout.NORTH);
        
        input.setPreferredSize(new Dimension(input.getPreferredSize().width, 40));
        p.add(input, BorderLayout.CENTER);
        
        return p;
    }

    // load all customer in dropdown
    private void populateCustomers() {
        for (User u : UserService.findByRole("CUSTOMER")) {
            cbCustomer.addItem(new UserItem(u));
        }
    }

    private void prefillDateTime() {
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        cbDay.setSelectedItem(String.format("%02d", tomorrow.getDayOfMonth()));
        cbMonth.setSelectedItem(String.format("%02d", tomorrow.getMonthValue()));
        cbYear.setSelectedItem(String.valueOf(tomorrow.getYear()));
        timeCombo.setSelectedItem("09:00");
    }

    private LocalDateTime getSelectedDateTime() throws Exception {
        int day = Integer.parseInt((String) cbDay.getSelectedItem());
        int month = Integer.parseInt((String) cbMonth.getSelectedItem());
        int year = Integer.parseInt((String) cbYear.getSelectedItem());
        
        LocalDate localDate = LocalDate.of(year, month, day);
        LocalTime localTime = LocalTime.parse((String) timeCombo.getSelectedItem());
        return LocalDateTime.of(localDate, localTime);
    }

    // find available technician
    private void doFindTechnicians() {
        LocalDateTime when;
        try {
            when = getSelectedDateTime();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Invalid date selected (e.g., February 30th). Please check your date.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int hours = Appointment.SERVICE_MAJOR.equals(cbService.getSelectedItem()) ? 3 : 1;
        
        cbTechnician.removeAllItems();
        List<User> avail = AppointmentService.findAvailableTechnicians(when, hours);
        
        if (avail.isEmpty()) {
            cbTechnician.addItem(new UserItem(null));
            JOptionPane.showMessageDialog(this, "No technicians are free for that slot.", "Unavailable", JOptionPane.WARNING_MESSAGE);
            return;
        }
        for (User u : avail) cbTechnician.addItem(new UserItem(u));
    }

    // validate and create appointment
    private void doCreate() {
        UserItem cust = (UserItem) cbCustomer.getSelectedItem();
        UserItem tech = (UserItem) cbTechnician.getSelectedItem();
        
        if (cust == null || cust.user == null) { JOptionPane.showMessageDialog(this, "Select a customer.", "Error", JOptionPane.ERROR_MESSAGE); return; }
        if (tech == null || tech.user == null) { JOptionPane.showMessageDialog(this, "Click 'Find Available' and select a technician.", "Error", JOptionPane.ERROR_MESSAGE); return; }
        
        Object selectedPlateObj = cbCarPlate.getSelectedItem();
        String plate = selectedPlateObj != null ? selectedPlateObj.toString().trim() : "";

        // Validation if customer has no cars
        if (plate.isEmpty() || plate.equals("-- No Cars Registered --")) {
            JOptionPane.showMessageDialog(this, "This customer has no registered cars. Please update their profile in the 'Manage Customers' page first.", "Cannot Create Appointment", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        LocalDateTime when;
        try {
            when = getSelectedDateTime();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Invalid date selected. Please check your date.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String service = (String) cbService.getSelectedItem();
        int hours = Appointment.SERVICE_MAJOR.equals(service) ? 3 : 1;
        
        if (!AppointmentService.isTechnicianAvailable(tech.user.getUserId(), when, hours)) {
            JOptionPane.showMessageDialog(this, "Technician became unavailable. Refresh and try again.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        Appointment a = new Appointment(AppointmentService.generateNewId(), cust.user.getUserId(), tech.user.getUserId(), me.getUserId(), service, when, Appointment.STATUS_SCHEDULED, "", "", plate);
        AppointmentService.add(a);
        
        JOptionPane.showMessageDialog(this, "Appointment " + a.getAppointmentId() + " scheduled successfully for Car Plate: " + plate, "Success", JOptionPane.INFORMATION_MESSAGE);
        
        if (onCreated != null) onCreated.run();
        dispose();
    }

    public static class UserItem {
        final User user;
        public UserItem(User u) { this.user = u; }
        @Override public String toString() { return user == null ? "-- Select Technician --" : user.getName() + " (" + user.getUserId() + ")"; }
    }
}